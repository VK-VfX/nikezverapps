/* Commute rain check. Pure rules, no browser: "Rain at 5:30, leave early".
   Same wording and thresholds as Purrcast (core/Commute.java) and the Android alarm (CommuteAlerts.java).
   A forecast `j` is an Open-Meteo response with hourly.time (ISO, local to the place), utc_offset_seconds, and the hourly
   precipitation_probability, precipitation and weather_code arrays. */
(function (root) {
  const BUFFER_MIN = 10, POP_WET = 60, MM_WET = 0.3;

  /* Epoch ms of the hour slot i of forecast j (the API's local times are shifted back by the place's UTC offset). */
  const slotMs = (j, i) => Date.parse(j.hourly.time[i] + 'Z') - (j.utc_offset_seconds || 0) * 1000;

  const isRainCode = c => (c >= 51 && c <= 67) || (c >= 80 && c <= 99);

  /* The hour that holds `atMs`, or -1 when the forecast does not reach it. */
  function hourAt(j, atMs) {
    if (!j || !j.hourly || !j.hourly.time || !j.hourly.time.length) return -1;
    for (let i = 0; i < j.hourly.time.length; i++) { const s = slotMs(j, i); if (atMs >= s && atMs < s + 3600000) return i; }
    return -1;
  }

  /* One number set for a chip: temperature, chance of rain and whether it counts as wet. */
  function chip(j, atMs) {
    const i = hourAt(j, atMs); if (i < 0) return null;
    const h = j.hourly, pop = Math.round(h.precipitation_probability ? (h.precipitation_probability[i] ?? 0) : 0), code = h.weather_code ? h.weather_code[i] : 0;
    const mm = h.precipitation ? (h.precipitation[i] ?? 0) : 0;
    return { t: Math.round(h.temperature_2m ? h.temperature_2m[i] : NaN), pop, code, mm, rain: pop >= 50 || isRainCode(code) || mm >= 0.3, storm: code >= 95 };
  }

  function isWet(h, i) {
    const pop = h.precipitation_probability ? (h.precipitation_probability[i] ?? 0) : 0, mm = h.precipitation ? (h.precipitation[i] ?? 0) : 0;
    return pop >= POP_WET || mm >= MM_WET || isRainCode(h.weather_code ? h.weather_code[i] : 0);
  }

  /* First and last wet moment inside [from, to] over any of the forecasts (the place you leave and the place you arrive), or null. */
  function wetSpan(forecasts, from, to) {
    let s = 0, e = 0;
    for (const j of forecasts) {
      if (!j || !j.hourly || !j.hourly.time) continue;
      for (let i = 0; i < j.hourly.time.length; i++) {
        const hs = slotMs(j, i), he = hs + 3600000;
        if (he <= from || hs >= to || !isWet(j.hourly, i)) continue;
        const a = Math.max(hs, from), b = Math.min(he, to);
        if (!s || a < s) s = a;
        if (b > e) e = b;
      }
    }
    return s ? { start: s, end: e } : null;
  }

  const cap = s => s.charAt(0).toUpperCase() + s.slice(1);

  /* state: 'dry' | 'start' (already wet when you leave, lasts) | 'clears' (wet at the start, eases) | 'trip' (rain starts on the way).
     fmt(ms) turns a time into text such as "5:30 PM". */
  function advice(forecasts, leaveMs, tripMin, fmt) {
    const trip = Math.max(10, tripMin || 30), from = leaveMs - BUFFER_MIN * 60000, to = leaveMs + trip * 60000;
    const span = wetSpan(forecasts, from, to);
    if (!span) return { state: 'dry', title: '', text: '' };
    const start = fmt(span.start), end = fmt(span.end);
    if (span.start <= from + 60000) {
      if (span.end < to - 5 * 60000) return { state: 'clears', start: span.start, end: span.end, title: `Wet start, clears by ${end}`, text: `Rain around ${fmt(leaveMs)}. It eases by ${end}, so a short wait or an umbrella both work.` };
      return { state: 'start', start: span.start, end: span.end, title: 'Rain when you leave', text: `Rain from ${start} through your trip. Umbrella, and give yourself extra time.` };
    }
    const leaveBy = Math.max(from, span.start - trip * 60000 - 5 * 60000), canBeat = leaveBy >= leaveMs - 45 * 60000 && leaveBy < leaveMs;
    return { state: 'trip', start: span.start, end: span.end, leaveBy, title: `Rain at ${start}, leave early`,
      text: `Rain from ${start}${canBeat ? `. Set off by ${fmt(leaveBy)} to beat it, or carry an umbrella.` : '. Take an umbrella.'}` };
  }

  /* "HH:MM" from a time input -> minutes after midnight, or -1. */
  function minutesOf(hhmm) { const m = /^(\d{1,2}):(\d{2})$/.exec(hhmm || ''); return m && +m[1] < 24 && +m[2] < 60 ? +m[1] * 60 + +m[2] : -1; }

  /* The next time (ms) the phone's clock reads `minuteOfDay`, skipping Saturday and Sunday when weekdaysOnly. */
  function nextLeave(minuteOfDay, nowMs, weekdaysOnly) {
    for (let d = 0; d < 9; d++) {
      const t = new Date(nowMs); t.setDate(t.getDate() + d); t.setHours(Math.floor(minuteOfDay / 60), minuteOfDay % 60, 0, 0);
      const dow = t.getDay();
      if (weekdaysOnly && (dow === 0 || dow === 6)) continue;
      if (t.getTime() > nowMs) return t.getTime();
    }
    return 0;
  }

  const api = { chip, advice, wetSpan, hourAt, minutesOf, nextLeave, commuteIsRainCode: isRainCode };
  if (typeof module !== 'undefined' && module.exports) module.exports = api; else root.Commute = api;
})(typeof window !== 'undefined' ? window : globalThis);
