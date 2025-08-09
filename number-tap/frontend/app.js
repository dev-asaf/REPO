
const API_BASE = (location.hostname === "localhost") ? "http://localhost:8080" : location.origin.replace(/\/$/, "");

const gridEl = document.getElementById('grid');
const timerEl = document.getElementById('timer');
const nextEl = document.getElementById('nextNumber');
const statusEl = document.getElementById('status');
const newBtn = document.getElementById('newGameBtn');
const resetBtn = document.getElementById('resetBtn');
const submitBtn = document.getElementById('submitBtn');
const submitStatus = document.getElementById('submitStatus');
const playerNameEl = document.getElementById('playerName');
const gridSizeEl = document.getElementById('gridSize');
const boardBody = document.querySelector('#board tbody');

let game = {
  gameId: null,
  seed: null,
  size: 25,
  next: 1,
  startAt: null,
  started: false,
  startTime: null,
  endTime: null,
  clicks: [],
  timerHandle: null
};

function fmt(ms) { return (ms/1000).toFixed(3) + ' s'; }

async function fetchLeaderboard() {
  try {
    const res = await fetch(`${API_BASE}/api/leaderboard/top?limit=20`);
    const data = await res.json();
    boardBody.innerHTML = data.map((r,i)=>`
      <tr>
        <td>${i+1}</td>
        <td>${r.playerName}</td>
        <td>${r.gridSize}</td>
        <td>${(r.millis/1000).toFixed(3)}</td>
        <td>${new Date(r.createdAt).toLocaleString()}</td>
      </tr>`).join('');
  } catch(e) { /* ignore */ }
}

function seededShuffle(arr, seed) {
  function mulberry32(a){ return function(){ a |= 0; a = a + 0x6D2B79F5 | 0; let t = Math.imul(a ^ a>>>15, 1 | a); t ^= t + Math.imul(t ^ t>>>7, 61 | t); return ((t ^ t>>>14) >>> 0) / 4294967296; }; }
  const rand = mulberry32(seed >>> 0);
  for(let i = arr.length - 1; i > 0; i--){
    const j = Math.floor(rand() * (i + 1));
    [arr[i], arr[j]] = [arr[j], arr[i]];
  }
  return arr;
}

function renderGrid(size, seed) {
  gridEl.dataset.size = String(size);
  const nums = Array.from({length:size}, (_,i)=>i+1);
  const shuffled = seededShuffle(nums, seed);
  gridEl.innerHTML = '';
  shuffled.forEach(n => {
    const b = document.createElement('button');
    b.className = 'tile';
    b.textContent = n;
    b.dataset.n = n;
    b.addEventListener('click', onTileClick);
    gridEl.appendChild(b);
  });
}

function setTilesEnabled(enabled) {
  gridEl.querySelectorAll('.tile').forEach(t => {
    t.classList.toggle('disabled', !enabled);
  });
}

function resetGameUI() {
  nextEl.textContent = '–';
  timerEl.textContent = '0.000 s';
  statusEl.textContent = 'Press “New Game” to start';
  submitStatus.textContent = '';
  submitBtn.disabled = true;
  resetBtn.disabled = true;
  setTilesEnabled(false);
}

async function newGame() {
  resetGameUI();
  game.size = parseInt(gridSizeEl.value, 10);
  const playerName = (playerNameEl.value || 'Player').trim().slice(0,20);

  const res = await fetch(`${API_BASE}/api/game/new?gridSize=${game.size}&playerName=${encodeURIComponent(playerName)}`);
  const data = await res.json();
  game.gameId = data.gameId;
  game.seed = data.seed;
  game.startAt = data.startAt;
  game.next = 1;
  game.clicks = [];
  game.started = false;
  game.startTime = null;
  game.endTime = null;

  renderGrid(game.size, game.seed);
  nextEl.textContent = '1';
  setTilesEnabled(false);
  statusEl.textContent = 'Get ready… starting in 3 seconds';
  resetBtn.disabled = false;

  const now = Date.now();
  const delay = Math.max(0, game.startAt - now);
  setTimeout(()=>{
    game.started = true;
    game.startTime = performance.now();
    setTilesEnabled(true);
    statusEl.textContent = 'Go!';
    game.timerHandle = requestAnimationFrame(updateTimer);
  }, delay);
}

function updateTimer() {
  if (!game.started) return;
  const t = performance.now() - game.startTime;
  timerEl.textContent = fmt(t);
  game.timerHandle = requestAnimationFrame(updateTimer);
}

function onTileClick(e) {
  if (!game.started) return;
  const n = parseInt(e.currentTarget.dataset.n, 10);
  if (n !== game.next) {
    e.currentTarget.animate([{transform:'scale(1.0)'},{transform:'scale(1.05)'},{transform:'scale(1.0)'}], {duration:120});
    return;
  }
  e.currentTarget.classList.add('hit');
  e.currentTarget.classList.add('disabled');
  const t = performance.now() - game.startTime;
  game.clicks.push({ n, t: Math.round(t) });
  game.next++;
  nextEl.textContent = (game.next <= game.size) ? game.next : '–';

  if (game.next > game.size) {
    game.started = false;
    game.endTime = performance.now();
    cancelAnimationFrame(game.timerHandle);
    setTilesEnabled(false);
    statusEl.textContent = 'Done! Submit your score.';
    submitBtn.disabled = false;
  }
}

async function submitScore() {
  submitBtn.disabled = true;
  submitStatus.textContent = 'Submitting…';
  try {
    const body = {
      gameId: game.gameId,
      seed: game.seed,
      gridSize: game.size,
      startMonotonicMs: Math.round(game.startTime ?? 0),
      endMonotonicMs: Math.round(game.endTime ?? 0),
      clicks: game.clicks,
      playerName: (playerNameEl.value || 'Player').trim().slice(0,20)
    };
    const res = await fetch(`${API_BASE}/api/score/submit`, {
      method:'POST', headers:{'Content-Type':'application/json'}, body: JSON.stringify(body)
    });
    const data = await res.json();
    if (res.ok) {
      submitStatus.textContent = `✔ Saved! Your time: ${(data.millis/1000).toFixed(3)} s.`;
      fetchLeaderboard();
    } else {
      submitStatus.textContent = `✖ ${data.message || 'Rejected'}`;
      submitBtn.disabled = false;
    }
  } catch (e) {
    submitStatus.textContent = '✖ Network error';
    submitBtn.disabled = false;
  }
}

newBtn.addEventListener('click', newGame);
resetBtn.addEventListener('click', ()=>{ location.reload(); });
submitBtn.addEventListener('click', submitScore);

fetchLeaderboard();
