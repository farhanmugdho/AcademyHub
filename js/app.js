/** * Sports Academy Management - Web App * Web version of https://github.com/tahmid029/MyProject * Data is persisted in localStorage. */(function () {
  'use strict';
  const STORAGE_KEY = 'sports_academy_data_v1';
  // ---------- Utilities ----------
  function uid() {
    return Date.now().toString(36) + Math.random().toString(36).slice(2, 7);
  }
  function escapeHtml(str) {
    return String(str ?? '')      .replace(/&/g, '&amp;')      .replace(/</g, '&lt;')      .replace(/>/g, '&gt;')      .replace(/"/g, '&quot;')      .replace(/'/g, '&#39;');
  }
  function fmtMoney(n) {
    const num = Number(n) || 0;
    return '$' + num.toLocaleString(undefined, {
 minimumFractionDigits: 0, maximumFractionDigits: 2 }
);
  }
  function todayLabel() {
    return new Date().toLocaleDateString(undefined, {
      weekday: 'long',      year: 'numeric',      month: 'long',      day: 'numeric'    }
);
  }
  function showToast(message) {
    const el = document.getElementById('toast');
    el.textContent = message;
    el.classList.add('show');
    clearTimeout(showToast._t);
    showToast._t = setTimeout(() => el.classList.remove('show'), 2600);
  }
  function setHint(id, message, isError) {
    const el = document.getElementById(id);
    if (!el) return;
    el.textContent = message || '';
    el.classList.toggle('show', !!message);
    el.classList.toggle('error', !!isError);
  }
  // ---------- Data ----------
  function defaultData() {
    return {
      sports: [        {
 id: uid(), name: 'Cricket', baseFee: 1500 }
,        {
 id: uid(), name: 'Football', baseFee: 1200 }
,        {
 id: uid(), name: 'Badminton', baseFee: 1000 }
      ],      coaches: [        {
 id: 1, name: 'Rahim Ahmed', experience: 8, skill: 'Batting', specialization: 'Cricket' }
,        {
 id: 2, name: 'Karim Hossain', experience: 6, skill: 'Fitness', specialization: 'Football' }
      ],      players: [        {
 id: 101, name: 'Sakib Hasan', age: 16, sportName: 'Cricket', coachId: 1, marks: [78, 85] }
,        {
 id: 102, name: 'Tamim Iqbal', age: 17, sportName: 'Football', coachId: 2, marks: [72] }
,        {
 id: 103, name: 'Nabil Rahman', age: 15, sportName: 'Cricket', coachId: 1, marks: [] }
      ],      attendance: [        {
 id: uid(), playerId: 101, month: 'April', present: 22, absent: 4 }
,        {
 id: uid(), playerId: 102, month: 'April', present: 20, absent: 6 }
      ],      fees: [        {
 id: uid(), playerId: 101, month: 'April', amount: 1500 }
,        {
 id: uid(), playerId: 102, month: 'April', amount: 1200 }
      ]    }
;
  }
  function loadData() {
    try {
      const raw = localStorage.getItem(STORAGE_KEY);
      if (!raw) return defaultData();
      const parsed = JSON.parse(raw);
      // basic shape validation
      if (!parsed || !Array.isArray(parsed.sports) || !Array.isArray(parsed.players)) {
        return defaultData();
      }
      return {
        sports: parsed.sports || [],        coaches: parsed.coaches || [],        players: parsed.players || [],        attendance: parsed.attendance || [],        fees: parsed.fees || []      }
;
    }
 catch (e) {
      return defaultData();
    }
  }
  let state = loadData();
  function saveData() {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  }
  function resetData() {
    if (!confirm('Reset all data to the demo sample? This will replace your current data.')) return;
    state = defaultData();
    saveData();
    renderAll();
    showToast('Demo data restored.');
  }
  // ---------- Lookups ----------
  function getCoachById(id) {
    return state.coaches.find(c => String(c.id) === String(id)) || null;
  }
  function getPlayerById(id) {
    return state.players.find(p => String(p.id) === String(id)) || null;
  }
  function getSportByName(name) {
    return state.sports.find(s => s.name === name) || null;
  }
  function coachLabel(coach) {
    if (!coach) return 'Not assigned';
    return coach.name + (coach.skill ? ' (' + coach.skill + ')' : '');
  }
  function latestMarks(player) {
    if (!player.marks || player.marks.length === 0) return null;
    return player.marks[player.marks.length - 1];
  }
  function avgMarks(player) {
    if (!player.marks || player.marks.length === 0) return null;
    const sum = player.marks.reduce((a, b) => a + Number(b), 0);
    return sum / player.marks.length;  }  function marksRating(marks) {    if (marks === null || marks === undefined) return { label: 'N/A', cls: 'badge-gray' };    if (marks >= 80) return { label: 'Excellent', cls: 'badge-green' };    if (marks >= 60) return { label: 'Good', cls: 'badge-blue' };    if (marks >= 40) return { label: 'Average', cls: 'badge-amber' };    return { label: 'Needs work', cls: 'badge-gray' };  }  // ---------- Navigation ----------
  const pageMeta = {    dashboard: { title: 'Dashboard', eyebrow: 'Overview' },    players: { title: 'Players', eyebrow: 'Management' },    coaches: { title: 'Coaches', eyebrow: 'Management' },    sports: { title: 'Sports', eyebrow: 'Management' },    attendance: { title: 'Attendance', eyebrow: 'Tracking' },    fees: { title: 'Fees', eyebrow: 'Tracking' },    performance: { title: 'Performance', eyebrow: 'Tracking' }  };  function showPage(page) {    document.querySelectorAll('.page').forEach(p => p.classList.toggle('active', p.id === 'page-' + page));    document.querySelectorAll('.nav-item[data-page]').forEach(btn => {      btn.classList.toggle('active', btn.getAttribute('data-page') === page);    });    const meta = pageMeta[page] || { title: page, eyebrow: '' };    document.getElementById('pageTitle').textContent = meta.title;    document.getElementById('pageEyebrow').textContent = meta.eyebrow;    // refresh selects when navigating
    syncAllSelects();    // re-render current page data
    renderPage(page);  }  function renderPage(page) {    switch (page) {      case 'dashboard': renderDashboard(); break;      case 'players': renderPlayers(); break;      case 'coaches': renderCoaches(); break;      case 'sports': renderSports(); break;      case 'attendance': renderAttendance(); break;      case 'fees': renderFees(); break;      case 'performance': renderPerformance(); break;    }  }  function renderAll() {    renderDashboard();    renderPlayers();    renderCoaches();    renderSports();    renderAttendance();    renderFees();    renderPerformance();    syncAllSelects();  }  // ---------- Dashboard ----------
  function renderDashboard() {    document.getElementById('statPlayers').textContent = state.players.length;    document.getElementById('statCoaches').textContent = state.coaches.length;    document.getElementById('statSports').textContent = state.sports.length;    const totalFees = state.fees.reduce((sum, f) => sum + (Number(f.amount) || 0), 0);    document.getElementById('statFees').textContent = fmtMoney(totalFees);    // recent players (last 5)
    const recent = state.players.slice().reverse().slice(0, 5);    const pBody = document.getElementById('dashboardPlayersBody');    if (recent.length === 0) {      pBody.innerHTML = '<tr><td colspan="5" class="empty-cell">No players yet. Add one from the Players page.</td></tr>';    } else {      pBody.innerHTML = recent.map(p => {        const coach = getCoachById(p.coachId);        return '<tr>' +          '<td class="mono">' + escapeHtml(p.id) + '</td>' +          '<td class="cell-primary">' + escapeHtml(p.name) + '</td>' +          '<td class="mono">' + escapeHtml(p.age) + '</td>' +          '<td>' + escapeHtml(p.sportName || 'Not assigned') + '</td>' +          '<td>' + escapeHtml(coach ? coach.name : 'Not assigned') + '</td>' +          '</tr>';      }).join('');    }    // sports overview
    const sBody = document.getElementById('dashboardSportsBody');    if (state.sports.length === 0) {      sBody.innerHTML = '<tr><td colspan="3" class="empty-cell">No sports yet.</td></tr>';    } else {      sBody.innerHTML = state.sports.map(s => {        const count = state.players.filter(p => p.sportName === s.name).length;        return '<tr>' +          '<td class="cell-primary">' + escapeHtml(s.name) + '</td>' +          '<td class="mono">' + fmtMoney(s.baseFee) + '</td>' +          '<td class="mono">' + count + '</td>' +          '</tr>';      }).join('');    }  }  // ---------- Players ----------
  function renderPlayers() {    const q = (document.getElementById('playerSearch').value || '').toLowerCase().trim();    const tbody = document.getElementById('playersBody');    const list = state.players.filter(p => {      if (!q) return true;      const coach = getCoachById(p.coachId);      const hay = [p.id, p.name, p.age, p.sportName, coach ? coach.name : ''].join(' ').toLowerCase();      return hay.indexOf(q) !== -1;    });    if (list.length === 0) {      tbody.innerHTML = '<tr><td colspan="7" class="empty-cell">' + (q ? 'No players match your search.' : 'No players yet. Add one using the form above.') + '</td></tr>';      return;    }    tbody.innerHTML = list.map(p => {      const coach = getCoachById(p.coachId);      const lm = latestMarks(p);      return '<tr>' +        '<td class="mono">' + escapeHtml(p.id) + '</td>' +        '<td class="cell-primary">' + escapeHtml(p.name) + '</td>' +        '<td class="mono">' + escapeHtml(p.age) + '</td>' +        '<td>' + (p.sportName ? escapeHtml(p.sportName) : '<span class="cell-muted">Not assigned</span>') + '</td>' +        '<td>' + (coach ? escapeHtml(coach.name) : '<span class="cell-muted">Not assigned</span>') + '</td>' +        '<td class="mono">' + (lm !== null ? escapeHtml(lm) : '<span class="cell-muted">—</span>') + '</td>' +        '<td><button class="btn btn-danger" data-action="delete-player" data-id="' + escapeHtml(p.id) + '">Remove</button></td>' +        '</tr>';    }).join('');  }  function handleAddPlayer(e) {    e.preventDefault();    setHint('playerFormHint', '', false);    const id = Number(document.getElementById('playerId').value);    const name = document.getElementById('playerName').value.trim();    const age = Number(document.getElementById('playerAge').value);    const sportName = document.getElementById('playerSport').value;    const coachIdRaw = document.getElementById('playerCoach').value;    const coachId = coachIdRaw ? Number(coachIdRaw) : null;    if (!id || !name || !age) {      setHint('playerFormHint', 'Please fill in all required fields.', true);      return;    }    if (age < 5 || age > 80) {      setHint('playerFormHint', 'Age must be between 5 and 80.', true);      return;    }    if (state.players.some(p => Number(p.id) === id)) {      setHint('playerFormHint', 'A player with this ID already exists.', true);      return;    }    state.players.push({      id: id,      name: name,      age: age,      sportName: sportName || '',      coachId: coachId,      marks: []    });    saveData();    document.getElementById('playerForm').reset();    setHint('playerFormHint', 'Player added successfully.', false);    renderPlayers();    renderDashboard();    syncAllSelects();    showToast('Player "' + name + '" added.');  }  function deletePlayer(id) {    const player = getPlayerById(id);    if (!player) return;    if (!confirm('Remove player "' + player.name + '" (ID: ' + player.id + ')? Their attendance, fees, and marks will also be removed.')) return;    state.players = state.players.filter(p => String(p.id) !== String(id));    state.attendance = state.attendance.filter(a => String(a.playerId) !== String(id));    state.fees = state.fees.filter(f => String(f.playerId) !== String(id));    saveData();    renderAll();    showToast('Player removed.');  }  // ---------- Coaches ----------
  function renderCoaches() {    const tbody = document.getElementById('coachesBody');    if (state.coaches.length === 0) {      tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">No coaches yet. Add one using the form above.</td></tr>';      return;    }    tbody.innerHTML = state.coaches.map(c => {      return '<tr>' +        '<td class="mono">' + escapeHtml(c.id) + '</td>' +        '<td class="cell-primary">' + escapeHtml(c.name) + '</td>' +        '<td class="mono">' + escapeHtml(c.experience) + ' yrs</td>' +        '<td>' + escapeHtml(c.skill) + '</td>' +        '<td>' + escapeHtml(c.specialization) + '</td>' +        '<td><button class="btn btn-danger" data-action="delete-coach" data-id="' + escapeHtml(c.id) + '">Remove</button></td>' +        '</tr>';    }).join('');  }  function handleAddCoach(e) {    e.preventDefault();    setHint('coachFormHint', '', false);    const id = Number(document.getElementById('coachId').value);    const name = document.getElementById('coachName').value.trim();    const experience = Number(document.getElementById('coachExp').value);    const skill = document.getElementById('coachSkill').value.trim();    const specialization = document.getElementById('coachSpec').value.trim();    if (!id || !name || !skill || !specialization || Number.isNaN(experience)) {      setHint('coachFormHint', 'Please fill in all fields.', true);      return;    }    if (experience < 0 || experience > 60) {      setHint('coachFormHint', 'Experience must be between 0 and 60 years.', true);      return;    }    if (state.coaches.some(c => Number(c.id) === id)) {      setHint('coachFormHint', 'A coach with this ID already exists.', true);      return;    }    state.coaches.push({ id, name, experience, skill, specialization });    saveData();    document.getElementById('coachForm').reset();    setHint('coachFormHint', 'Coach added successfully.', false);    renderCoaches();    renderDashboard();    syncAllSelects();    showToast('Coach "' + name + '" added.');  }  function deleteCoach(id) {    const coach = getCoachById(id);    if (!coach) return;    const assigned = state.players.filter(p => String(p.coachId) === String(id)).length;    const msg = assigned > 0      ? 'Remove coach "' + coach.name + '"? ' + assigned + ' player(s) will be unassigned from this coach.'      : 'Remove coach "' + coach.name + '"?';    if (!confirm(msg)) return;    state.coaches = state.coaches.filter(c => String(c.id) !== String(id));    state.players.forEach(p => { if (String(p.coachId) === String(id)) p.coachId = null; });    saveData();    renderAll();    showToast('Coach removed.');  }  // ---------- Sports ----------
  function renderSports() {    const tbody = document.getElementById('sportsBody');    if (state.sports.length === 0) {      tbody.innerHTML = '<tr><td colspan="4" class="empty-cell">No sports yet. Add one using the form above.</td></tr>';      return;    }    tbody.innerHTML = state.sports.map(s => {      const count = state.players.filter(p => p.sportName === s.name).length;      return '<tr>' +        '<td class="cell-primary">' + escapeHtml(s.name) + '</td>' +        '<td class="mono">' + fmtMoney(s.baseFee) + '</td>' +        '<td class="mono">' + count + '</td>' +        '<td><button class="btn btn-danger" data-action="delete-sport" data-id="' + escapeHtml(s.id) + '">Remove</button></td>' +        '</tr>';    }).join('');  }  function handleAddSport(e) {    e.preventDefault();    setHint('sportFormHint', '', false);    const name = document.getElementById('sportName').value.trim();    const baseFee = Number(document.getElementById('sportFee').value);    if (!name) {      setHint('sportFormHint', 'Please enter a sport name.', true);      return;    }    if (Number.isNaN(baseFee) || baseFee < 0) {      setHint('sportFormHint', 'Base fee must be 0 or more.', true);      return;    }    const exists = state.sports.some(s => s.name.toLowerCase() === name.toLowerCase());    if (exists) {      setHint('sportFormHint', 'This sport already exists.', true);      return;    }    state.sports.push({ id: uid(), name: name, baseFee: baseFee });    saveData();    document.getElementById('sportForm').reset();    setHint('sportFormHint', 'Sport added successfully.', false);    renderSports();    renderDashboard();    syncAllSelects();    showToast('Sport "' + name + '" added.');  }  function deleteSport(id) {    const sport = state.sports.find(s => s.id === id);    if (!sport) return;    const assigned = state.players.filter(p => p.sportName === sport.name).length;    const msg = assigned > 0      ? 'Remove "' + sport.name + '"? ' + assigned + ' player(s) will be unassigned from this sport.'      : 'Remove "' + sport.name + '"?';    if (!confirm(msg)) return;    state.sports = state.sports.filter(s => s.id !== id);    state.players.forEach(p => { if (p.sportName === sport.name) p.sportName = ''; });    saveData();    renderAll();    showToast('Sport removed.');  }  // ---------- Attendance ----------
  function renderAttendance() {    const filter = document.getElementById('attendanceFilter').value;    const tbody = document.getElementById('attendanceBody');    let list = state.attendance.slice().reverse();    if (filter) {      list = list.filter(a => String(a.playerId) === String(filter));    }    if (list.length === 0) {      tbody.innerHTML = '<tr><td colspan="5" class="empty-cell">' + (filter ? 'No attendance records for this player.' : 'No attendance records yet.') + '</td></tr>';      return;    }    tbody.innerHTML = list.map(a => {      const player = getPlayerById(a.playerId);      const total = (Number(a.present) || 0) + (Number(a.absent) || 0);      const pct = total > 0 ? Math.round((Number(a.present) / total) * 100) : 0;      const pctClass = pct >= 75 ? 'badge-green' : (pct >= 50 ? 'badge-amber' : 'badge-gray');      return '<tr>' +        '<td class="cell-primary">' + escapeHtml(player ? player.name : 'Unknown (ID: ' + a.playerId + ')') + '</td>' +        '<td>' + escapeHtml(a.month) + '</td>' +        '<td class="mono">' + escapeHtml(a.present) + '</td>' +        '<td class="mono">' + escapeHtml(a.absent) + '</td>' +        '<td><span class="badge ' + pctClass + '">' + pct + '%</span></td>' +        '</tr>';    }).join('');  }  function handleAddAttendance(e) {    e.preventDefault();    setHint('attendanceFormHint', '', false);    const playerId = Number(document.getElementById('attendancePlayer').value);    const month = document.getElementById('attendanceMonth').value;    const present = Number(document.getElementById('attendancePresent').value);    const absent = Number(document.getElementById('attendanceAbsent').value);    if (!playerId || !month) {      setHint('attendanceFormHint', 'Please select a player and month.', true);      return;    }    if (Number.isNaN(present) || Number.isNaN(absent) || present < 0 || absent < 0) {      setHint('attendanceFormHint', 'Present and absent days must be 0 or more.', true);      return;    }    if (present > 31 || absent > 31) {      setHint('attendanceFormHint', 'Days cannot exceed 31.', true);      return;    }    // Update existing record for same player+month, or add new
    const existing = state.attendance.find(a => String(a.playerId) === String(playerId) && a.month === month);    if (existing) {      existing.present = present;      existing.absent = absent;      setHint('attendanceFormHint', 'Attendance updated for ' + month + '.', false);      showToast('Attendance updated.');    } else {      state.attendance.push({ id: uid(), playerId, month, present, absent });      setHint('attendanceFormHint', 'Attendance saved.', false);      showToast('Attendance recorded.');    }    saveData();    document.getElementById('attendanceForm').reset();    renderAttendance();  }  // ---------- Fees ----------
  function renderFees() {    const tbody = document.getElementById('feesBody');    const list = state.fees.slice().reverse();    const total = state.fees.reduce((sum, f) => sum + (Number(f.amount) || 0), 0);    document.getElementById('feeTotalBadge').textContent = 'Total: ' + fmtMoney(total);    if (list.length === 0) {      tbody.innerHTML = '<tr><td colspan="4" class="empty-cell">No fee records yet.</td></tr>';      return;    }    tbody.innerHTML = list.map(f => {      const player = getPlayerById(f.playerId);      const sport = player ? (player.sportName || '—') : '—';      return '<tr>' +        '<td class="cell-primary">' + escapeHtml(player ? player.name : 'Unknown (ID: ' + f.playerId + ')') + '</td>' +        '<td>' + escapeHtml(sport) + '</td>' +        '<td>' + escapeHtml(f.month) + '</td>' +        '<td class="mono">' + fmtMoney(f.amount) + '</td>' +        '</tr>';    }).join('');  }  function handleAddFee(e) {    e.preventDefault();    setHint('feeFormHint', '', false);    const playerId = Number(document.getElementById('feePlayer').value);    const month = document.getElementById('feeMonth').value;    const amount = Number(document.getElementById('feeAmount').value);    if (!playerId || !month) {      setHint('feeFormHint', 'Please select a player and month.', true);      return;    }    if (Number.isNaN(amount) || amount < 0) {      setHint('feeFormHint', 'Amount must be 0 or more.', true);      return;    }    state.fees.push({ id: uid(), playerId, month, amount });    saveData();    document.getElementById('feeForm').reset();    // keep month selection friendly? reset clears it; that's fine
    setHint('feeFormHint', 'Fee recorded successfully.', false);
    renderFees();
    renderDashboard();
    showToast('Fee recorded.');
  }
  // ---------- Performance ----------
  function renderPerformance() {
    const tbody = document.getElementById('performanceBody');
    if (state.players.length === 0) {
      tbody.innerHTML = '<tr><td colspan="6" class="empty-cell">No players yet. Add players first.</td></tr>';
      return;
    }
    tbody.innerHTML = state.players.map(p => {
      const lm = latestMarks(p);
      const avg = avgMarks(p);
      const rating = marksRating(lm !== null ? lm : (avg !== null ? avg : null));
      const entries = (p.marks && p.marks.length) || 0;
      return '<tr>' +        '<td class="cell-primary">' + escapeHtml(p.name) + '</td>' +        '<td>' + (p.sportName ? escapeHtml(p.sportName) : '<span class="cell-muted">—</span>') + '</td>' +        '<td class="mono">' + (lm !== null ? escapeHtml(lm) : '<span class="cell-muted">—</span>') + '</td>' +        '<td class="mono">' + (avg !== null ? escapeHtml(avg.toFixed(1)) : '<span class="cell-muted">—</span>') + '</td>' +        '<td class="mono">' + entries + '</td>' +        '<td><span class="badge ' + rating.cls + '">' + rating.label + '</span></td>' +        '</tr>';
    }
).join('');
  }
  function handleAddPerformance(e) {
    e.preventDefault();
    setHint('performanceFormHint', '', false);
    const playerId = Number(document.getElementById('performancePlayer').value);
    const marks = Number(document.getElementById('performanceMarks').value);
    if (!playerId) {
      setHint('performanceFormHint', 'Please select a player.', true);
      return;
    }
    if (Number.isNaN(marks) || marks < 0 || marks > 100) {
      setHint('performanceFormHint', 'Marks must be between 0 and 100.', true);
      return;
    }
    const player = getPlayerById(playerId);
    if (!player) {
      setHint('performanceFormHint', 'Selected player not found.', true);
      return;
    }
    if (!Array.isArray(player.marks)) player.marks = [];
    player.marks.push(marks);
    saveData();
    document.getElementById('performanceForm').reset();
    setHint('performanceFormHint', 'Marks saved for ' + player.name + '.', false);
    renderPerformance();
    renderPlayers();
    renderDashboard();
    showToast('Performance marks saved.');
  }
  // ---------- Select syncing ----------
  function syncAllSelects() {
    syncSportSelect();
    syncCoachSelect();
    syncPlayerSelects();
  }
  function syncSportSelect() {
    const sel = document.getElementById('playerSport');
    const current = sel.value;
    let html = '<option value="">Not assigned</option>';
    state.sports.forEach(s => {
      html += '<option value="' + escapeHtml(s.name) + '">' + escapeHtml(s.name) + '</option>';
    }
);
    sel.innerHTML = html;
    // restore if still valid
    if (current && state.sports.some(s => s.name === current)) sel.value = current;
  }
  function syncCoachSelect() {
    const sel = document.getElementById('playerCoach');
    const current = sel.value;
    let html = '<option value="">Not assigned</option>';
    state.coaches.forEach(c => {
      html += '<option value="' + escapeHtml(c.id) + '">' + escapeHtml(c.name) + ' (' + escapeHtml(c.skill) + ')</option>';
    }
);
    sel.innerHTML = html;
    if (current && state.coaches.some(c => String(c.id) === String(current))) sel.value = current;
  }
  function syncPlayerSelects() {
    const playerOptions = '<option value="">Select a player</option>' +      state.players.map(p => '<option value="' + escapeHtml(p.id) + '">' + escapeHtml(p.name) + ' (ID: ' + escapeHtml(p.id) + ')</option>').join('');
    const att = document.getElementById('attendancePlayer');
    const fee = document.getElementById('feePlayer');
    const perf = document.getElementById('performancePlayer');
    const filter = document.getElementById('attendanceFilter');
    const prevAtt = att.value;
    const prevFee = fee.value;
    const prevPerf = perf.value;
    const prevFilter = filter.value;
    att.innerHTML = playerOptions;
    fee.innerHTML = playerOptions;
    perf.innerHTML = playerOptions;
    filter.innerHTML = '<option value="">All players</option>' +      state.players.map(p => '<option value="' + escapeHtml(p.id) + '">' + escapeHtml(p.name) + '</option>').join('');
    if (prevAtt && state.players.some(p => String(p.id) === String(prevAtt))) att.value = prevAtt;
    if (prevFee && state.players.some(p => String(p.id) === String(prevFee))) fee.value = prevFee;
    if (prevPerf && state.players.some(p => String(p.id) === String(prevPerf))) perf.value = prevPerf;
    if (prevFilter && state.players.some(p => String(p.id) === String(prevFilter))) filter.value = prevFilter;
  }
  // ---------- Events ----------
  function bindEvents() {
    // Nav
    document.querySelectorAll('.nav-item[data-page]').forEach(btn => {
      btn.addEventListener('click', () => {
        showPage(btn.getAttribute('data-page'));
      }
);
    }
);
    // Dashboard "view all" / "manage" links
    document.querySelectorAll('[data-goto]').forEach(btn => {
      btn.addEventListener('click', () => showPage(btn.getAttribute('data-goto')));
    }
);
    // Forms
    document.getElementById('playerForm').addEventListener('submit', handleAddPlayer);
    document.getElementById('coachForm').addEventListener('submit', handleAddCoach);
    document.getElementById('sportForm').addEventListener('submit', handleAddSport);
    document.getElementById('attendanceForm').addEventListener('submit', handleAddAttendance);
    document.getElementById('feeForm').addEventListener('submit', handleAddFee);
    document.getElementById('performanceForm').addEventListener('submit', handleAddPerformance);
    // Search / filter
    document.getElementById('playerSearch').addEventListener('input', renderPlayers);
    document.getElementById('attendanceFilter').addEventListener('change', renderAttendance);
    // Reset
    document.getElementById('resetDataBtn').addEventListener('click', resetData);
    // Table action delegation
    document.addEventListener('click', (e) => {
      const btn = e.target.closest('[data-action]');
      if (!btn) return;
      const action = btn.getAttribute('data-action');
      const id = btn.getAttribute('data-id');
      if (action === 'delete-player') deletePlayer(id);
      if (action === 'delete-coach') deleteCoach(Number(id));
      if (action === 'delete-sport') deleteSport(id);
    }
);
  }
  // ---------- Init ----------
  function init() {
    document.getElementById('todayPill').textContent = todayLabel();
    bindEvents();
    syncAllSelects();
    renderAll();
    showPage('dashboard');
  }
  if (document.readyState === 'loading') {
    document.addEventListener('DOMContentLoaded', init);
  }
 else {
    init();
  }
}
)();
