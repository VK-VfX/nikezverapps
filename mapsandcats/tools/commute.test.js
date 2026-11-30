// Checks the commute rain rules. Usage: node mapsandcats/tools/commute.test.js
const { chip, advice, wetSpan, minutesOf, nextLeave } = require('../commute.js');
let fail = 0;
const check = (what, ok, extra = '') => { console.log(`${ok ? 'ok  ' : 'FAIL'} ${what}${extra ? ' | ' + extra : ''}`); if (!ok) fail++; };

// A Kuala Lumpur-style forecast (UTC+8): hourly from local midnight of 2026-11-30.
const mk = (rainHour, pop = 90, mm = 4) => {
  const time = [], p = [], r = [], c = [], t = [];
  for (let i = 0; i < 48; i++) { time.push(`2026-11-${i < 24 ? '30' : '31'}T${String(i % 24).padStart(2, '0')}:00`.replace('11-31', '12-01')); p.push(i === rainHour ? pop : 10); r.push(i === rainHour ? mm : 0); c.push(i === rainHour ? 63 : 1); t.push(30); }
  return { utc_offset_seconds: 28800, hourly: { time, precipitation_probability: p, precipitation: r, weather_code: c, temperature_2m: t } };
};
const at = (h, m = 0) => Date.parse(`2026-11-30T${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}:00Z`) - 8 * 3600000; // local time -> epoch ms
const fmt = ms => { const d = new Date(ms + 8 * 3600000); return `${d.getUTCHours()}:${String(d.getUTCMinutes()).padStart(2, '0')}`; };

const dry = mk(-1);
check('dry evening gives no alert', advice([dry], at(17, 45), 30, fmt).state === 'dry');
const eve = mk(18);
const a = advice([eve], at(17, 45), 30, fmt);
check('rain at 18:00 starts mid-trip', a.state === 'trip' && a.title === 'Rain at 18:00, leave early', a.title);
check('suggests leaving earlier', a.leaveBy < at(17, 45) && a.leaveBy >= at(17, 0), fmt(a.leaveBy));
const now = advice([mk(17)], at(17, 15), 30, fmt);
check('wet already when leaving is flagged', now.state === 'start' || now.state === 'clears', now.title);
const two = advice([dry, eve], at(17, 45), 30, fmt);
check('rain at the other end of the trip counts', two.state === 'trip', two.title);
check('wetSpan is null when dry', wetSpan([dry], at(8), at(9)) === null);
const c = chip(eve, at(18, 20));
check('chip reads the hour', c && c.rain && c.pop === 90 && c.t === 30);
check('chip is null outside the forecast', chip(eve, at(23) + 5 * 86400000) === null);
check('minutesOf parses', minutesOf('08:05') === 485 && minutesOf('25:00') === -1 && minutesOf('') === -1);
// weekday skipping: from Saturday 2026-11-28 10:00 the next 08:00 on weekdays is Monday 30th
const sat = new Date(2026, 10, 28, 10, 0, 0).getTime(), nl = new Date(nextLeave(8 * 60, sat, true));
check('weekdays only skips the weekend', nl.getDay() === 1 && nl.getHours() === 8, nl.toString());
check('every day takes tomorrow', new Date(nextLeave(8 * 60, sat, false)).getDay() === 0);
console.log(fail ? `${fail} FAILED` : 'ALL OK'); process.exit(fail ? 1 : 0);
