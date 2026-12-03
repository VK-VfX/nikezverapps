/* Festive 2026: which window the phone's local calendar date falls in, and what that changes. Pure rules, no browser: checked against
   docs/festive-vectors.json by tools/festive.test.js, the same vectors Purrcast and Zamoled use. No network, no weather: only the date.
   Windows (inclusive): season 4-13 Dec, doomsday 14-20 Dec (peak Fri 18), christmas 21-27 Dec (peak Fri 25), afterglow 28 Dec-3 Jan 2027. */
(function (root) {
  const DAY = 86400000;
  const utc = (y, m, d) => Date.UTC(y, m - 1, d) / DAY;          // whole days since 1970-01-01, no DST in the way
  const SEASON_FROM = utc(2026, 12, 4), DOOM_FROM = utc(2026, 12, 14), DOOM_PEAK = utc(2026, 12, 18), DOOM_TO = utc(2026, 12, 20);
  const XMAS_FROM = utc(2026, 12, 21), XMAS_PEAK = utc(2026, 12, 25), XMAS_TO = utc(2026, 12, 27), GLOW_FROM = utc(2026, 12, 28), GLOW_TO = utc(2027, 1, 3);
  const NONE = Object.freeze({ phase: 'none', event: null, daysTo: null, stage: null });

  /* Accepts a Date (its local calendar day) or 'YYYY-MM-DD'. */
  function dayOf(date) {
    if (typeof date === 'string') { const m = /^(\d{4})-(\d{2})-(\d{2})/.exec(date); return m ? utc(+m[1], +m[2], +m[3]) : NaN; }
    return utc(date.getFullYear(), date.getMonth() + 1, date.getDate());
  }
  const event = (name, peak, d) => ({ phase: name, event: name, daysTo: d <= peak ? peak - d : null, stage: d < peak ? 'countdown' : d === peak ? 'peak' : 'after' });

  /* The window for a date: { phase: none|season|doomsday|christmas|afterglow, event, daysTo, stage } (the vectors' shape). */
  function phase(date) {
    const d = dayOf(date);
    if (!(d >= SEASON_FROM && d <= GLOW_TO)) return NONE;
    if (d < DOOM_FROM) return { phase: 'season', event: null, daysTo: null, stage: null };
    if (d <= DOOM_TO) return event('doomsday', DOOM_PEAK, d);
    if (d < XMAS_FROM) return NONE;                                   // not reachable (the windows touch), kept so a gap can never mislabel a day
    if (d <= XMAS_TO) return event('christmas', XMAS_PEAK, d);
    return { phase: 'afterglow', event: null, daysTo: null, stage: null };
  }

  /* What the phone's switches allow. Festive look off: the normal app. Doomsday Week off: the doomsday dates wear the season look. */
  function effective(ph, prefs) {
    const p = prefs || {};
    if (!ph || ph.phase === 'none' || p.festive === false) return NONE;
    if (ph.phase === 'doomsday' && p.doomsday === false) return { phase: 'season', event: null, daysTo: null, stage: null };
    return ph;
  }

  /* Hero cat look: 5 season and afterglow, 6 doomsday, 7 christmas; outside the windows the usual random one of the five everyday looks. */
  const BASE_LOOKS = 5, LOOKS = 8;
  const FESTIVE_LOOK = { season: 5, afterglow: 5, doomsday: 6, christmas: 7 };
  const heroLook = (ph, rnd) => FESTIVE_LOOK[ph && ph.phase] ?? Math.floor((rnd === undefined ? Math.random() : rnd) * BASE_LOOKS);

  /* Falling snow: only in the snowy windows, only when the switch is on, never under "remove animations". Doomsday never snows. */
  const snowing = (ph, prefs, reducedMotion) => !!ph && (ph.phase === 'season' || ph.phase === 'christmas' || ph.phase === 'afterglow') && (prefs || {}).snow !== false && !reducedMotion;
  /* The flake-shaped catch puff follows the same windows as the look (doomsday keeps the teal and violet one). */
  const flakePuff = ph => !!ph && (ph.phase === 'season' || ph.phase === 'christmas' || ph.phase === 'afterglow');

  const DOOM_LINES = ['Weather: yes. Doom: also yes.', 'Doom Claus checked the sky. Respect.', 'Mind the Doom, mind the rain lah.', 'Almost here. Drink water.'];
  const plural = n => n + (n === 1 ? ' DAY' : ' DAYS');
  /* The Cat Club card: { label, head, line, sub }. Copy from docs/FESTIVE.md; no weather claims. `day` only picks the rotating Doomsday line. */
  function card(ph, date) {
    if (!ph || ph.phase === 'none') return null;
    const day = date === undefined ? 0 : dayOf(date);
    if (ph.phase === 'doomsday') {
      const head = ph.stage === 'peak' ? 'DOOMSDAY' : ph.stage === 'after' ? 'DOOMSDAY WEEK, FINAL DAYS' : plural(ph.daysTo) + ' TO DOOMSDAY';
      return ph.stage === 'peak'
        ? { label: 'DOOMSDAY WEEK', head, line: 'Doomsday Day. Fitting.', sub: 'Doom Claus cats are out on Quest today.' }
        : { label: 'DOOMSDAY WEEK', head, line: DOOM_LINES[((day % 4) + 4) % 4], sub: '' };
    }
    if (ph.phase === 'christmas') {
      if (ph.stage === 'peak') return { label: 'MERRY CHRISTMAS', head: 'CHRISTMAS DAY', line: 'Selamat Hari Natal, Shah Alam.', sub: 'Zero snow, plenty of mamak.' };
      return { label: 'CHRISTMAS WEEK', head: ph.stage === 'after' ? 'BOXING WEEKEND' : plural(ph.daysTo) + ' TO CHRISTMAS', line: '0% snow. 100% jingle lah.', sub: '' };
    }
    return { label: 'FESTIVE FORECAST', head: '0% snow. 100% Doom lah.', line: 'Santa is on leave in Shah Alam. Doom Claus covers with an umbrella.', sub: '' };
  }

  /* Quest's rare festive cat for a day, or null. Only the peak days: Fri 18 Dec Doom Claus cats (5x the rarest everyday cat's spawn weight),
     Fri 25 Dec the Santa cat. Both give +90 XP a catch, which is the existing top XP, so levels and streaks are untouched. */
  const RARE_BASE_WEIGHT = 2;      // the heart-eyes cat, the rarest everyday cat
  function rareCat(ph) {
    if (!ph) return null;
    if (ph.phase === 'doomsday' && ph.stage === 'peak') return { kind: 'doom', xp: 90, w: 5 * RARE_BASE_WEIGHT, notice: 'Doom Claus cats everywhere', caught: 'Doom Claus cat!' };
    if (ph.phase === 'christmas' && ph.stage === 'peak') return { kind: 'santa', xp: 90, w: 4, notice: 'Santa cat is out for a walk', caught: 'Santa cat dropped a gift!' };
    return null;
  }
  /* Weighted pick: `types` have w, `roll` is in [0,1). The same roll gives the same cat, so tests can be exact. */
  function pickType(types, roll) {
    let r = roll * types.reduce((a, t) => a + t.w, 0);
    for (const t of types) { if ((r -= t.w) < 0) return t; }
    return types[types.length - 1];
  }

  const api = { phase, effective, heroLook, snowing, flakePuff, card, rareCat, pickType, BASE_LOOKS, LOOKS };
  if (typeof module !== 'undefined' && module.exports) module.exports = api; else root.Festive = api;
})(typeof window !== 'undefined' ? window : globalThis);
