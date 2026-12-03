// Runs every case in docs/festive-vectors.json through Festive.phase, plus the switch, look, card and rare-cat rules. Usage: node mapsandcats/tools/festive.test.js
const fs = require('fs'), path = require('path');
const F = require('../festive.js');
const cases = JSON.parse(fs.readFileSync(path.join(__dirname, '../../docs/festive-vectors.json'), 'utf8')).cases;
let fail = 0, n = 0;
const check = (name, what, got, want) => { n++; if (String(got) !== String(want)) { console.log(`FAIL ${name}: ${what} got ${got} want ${want}`); fail++; } };
for (const c of cases) {
  // by string, and by a local Date at midday and just after midnight (the phone's own calendar day)
  const [y, m, d] = c.date.split('-').map(Number);
  for (const [how, input] of [['string', c.date], ['noon', new Date(y, m - 1, d, 12)], ['00:00:01', new Date(y, m - 1, d, 0, 0, 1)], ['23:59', new Date(y, m - 1, d, 23, 59, 59)]]) {
    const p = F.phase(input);
    check(c.date + ' ' + how, 'phase', p.phase, c.phase); check(c.date + ' ' + how, 'event', p.event, c.event);
    check(c.date + ' ' + how, 'daysTo', p.daysTo, c.daysTo); check(c.date + ' ' + how, 'stage', p.stage, c.stage);
  }
}
// switches: festive off = normal app everywhere; Doomsday Week off = season look on the doomsday dates only
for (const c of cases) {
  const ph = F.phase(c.date);
  check(c.date, 'festive off', F.effective(ph, { festive: false }).phase, 'none');
  check(c.date, 'doomsday off', F.effective(ph, { doomsday: false }).phase, c.phase === 'doomsday' ? 'season' : c.phase);
  check(c.date, 'defaults keep the phase', F.effective(ph, {}).phase, c.phase);
  check(c.date, 'doomsday off keeps no countdown', F.effective(ph, { doomsday: false }).daysTo, c.phase === 'doomsday' ? 'null' : c.daysTo);
}
// look: 5 season and afterglow, 6 doomsday, 7 christmas; the everyday random one stays within 0..4
const look = ds => F.heroLook(F.phase(ds), 0.99);
check('look', 'season', look('2026-12-06'), 5); check('look', 'afterglow', look('2026-12-30'), 5);
check('look', 'doomsday', look('2026-12-16'), 6); check('look', 'christmas', look('2026-12-23'), 7);
check('look', 'none low', F.heroLook(F.phase('2026-11-30'), 0), 0); check('look', 'none high', F.heroLook(F.phase('2026-11-30'), 0.999), 4);
check('look', 'LOOKS', F.LOOKS, 8);
// snow: not in doomsday, not under reduced motion, not with the switch off
const snow = (ds, prefs, rm) => F.snowing(F.effective(F.phase(ds), prefs), prefs, rm);
check('snow', 'season on', snow('2026-12-06', {}, false), true); check('snow', 'doomsday', snow('2026-12-16', {}, false), false);
check('snow', 'christmas', snow('2026-12-23', {}, false), true); check('snow', 'afterglow', snow('2026-12-30', {}, false), true);
check('snow', 'reduced motion', snow('2026-12-06', {}, true), false); check('snow', 'switch off', snow('2026-12-06', { snow: false }, false), false);
check('snow', 'festive off', snow('2026-12-06', { festive: false }, false), false); check('snow', 'none', snow('2026-12-01', {}, false), false);
check('snow', 'doomsday off falls back to season snow', snow('2026-12-16', { doomsday: false }, false), true);
// card copy
const cap = ds => F.card(F.phase(ds), ds);
check('card', 'doom 4', cap('2026-12-14').head, '4 DAYS TO DOOMSDAY'); check('card', 'doom 1', cap('2026-12-17').head, '1 DAY TO DOOMSDAY');
check('card', 'doom peak', cap('2026-12-18').head, 'DOOMSDAY'); check('card', 'doom peak line', cap('2026-12-18').line, 'Doomsday Day. Fitting.');
check('card', 'doom after', cap('2026-12-19').head, 'DOOMSDAY WEEK, FINAL DAYS'); check('card', 'doom label', cap('2026-12-15').label, 'DOOMSDAY WEEK');
check('card', 'xmas 4', cap('2026-12-21').head, '4 DAYS TO CHRISTMAS'); check('card', 'xmas 1', cap('2026-12-24').head, '1 DAY TO CHRISTMAS');
check('card', 'xmas peak', cap('2026-12-25').head, 'CHRISTMAS DAY'); check('card', 'xmas peak label', cap('2026-12-25').label, 'MERRY CHRISTMAS');
check('card', 'xmas after', cap('2026-12-26').head, 'BOXING WEEKEND'); check('card', 'xmas label', cap('2026-12-22').label, 'CHRISTMAS WEEK');
check('card', 'season label', cap('2026-12-05').label, 'FESTIVE FORECAST'); check('card', 'afterglow no countdown', cap('2026-12-29').head, '0% snow. 100% Doom lah.');
check('card', 'none', cap('2026-12-01'), null);
const seen = new Set(); for (const ds of ['2026-12-14', '2026-12-15', '2026-12-16', '2026-12-17']) seen.add(cap(ds).line); check('card', 'doomsday lines rotate', seen.size, 4);
for (const c of cases) { const k = F.card(F.phase(c.date), c.date); if (k) for (const t of [k.label, k.head, k.line, k.sub]) check(c.date, 'copy has no emoji or weather word', /[\u{1F300}-\u{1FAFF}☀-➿]|\b(sunny|rainy|forecast of rain)\b/u.test(t), false); }
// rare cats: only on the two peak Fridays, 90 XP each, 5x the rarest everyday weight for Doom Claus
for (const c of cases) {
  const r = F.rareCat(F.phase(c.date));
  check(c.date, 'rare cat only on a peak day', r ? r.kind : null, c.date === '2026-12-18' ? 'doom' : c.date === '2026-12-25' ? 'santa' : 'null');
}
check('rare', 'doom xp', F.rareCat(F.phase('2026-12-18')).xp, 90); check('rare', 'doom weight', F.rareCat(F.phase('2026-12-18')).w, 10);
check('rare', 'santa xp', F.rareCat(F.phase('2026-12-25')).xp, 90);
check('rare', 'doomsday off: no doom cat', F.rareCat(F.effective(F.phase('2026-12-18'), { doomsday: false })), null);
check('rare', 'festive off: no santa cat', F.rareCat(F.effective(F.phase('2026-12-25'), { festive: false })), null);
const T = [{ id: 'a', w: 3 }, { id: 'b', w: 1 }];
check('pick', 'low', F.pickType(T, 0).id, 'a'); check('pick', 'edge a', F.pickType(T, 0.74).id, 'a'); check('pick', 'edge b', F.pickType(T, 0.75).id, 'b'); check('pick', 'top', F.pickType(T, 0.9999).id, 'b');
if (fail) { console.log(fail + ' failures of ' + n); process.exit(1); }
console.log('OK ' + cases.length + ' vector cases, ' + n + ' checks');
