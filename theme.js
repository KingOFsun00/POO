const root = document.documentElement;

// Theme toggle (dark/light)
const themeToggle = document.getElementById('themeToggle');
const prefersDark = window.matchMedia('(prefers-color-scheme: dark)');

function setTheme(mode){
  root.dataset.theme = mode;
  localStorage.setItem('theme', mode);
}

function initTheme(){
  const saved = localStorage.getItem('theme');
  const system = prefersDark.matches ? 'dark' : 'light';
  const mode = saved || system;
  setTheme(mode);
  if(themeToggle){ themeToggle.checked = mode === 'light'; }
}

prefersDark.addEventListener('change', e => {
  const saved = localStorage.getItem('theme');
  if(!saved){ setTheme(e.matches ? 'dark' : 'light'); }
});

if(themeToggle){
  themeToggle.addEventListener('change', () => setTheme(themeToggle.checked ? 'light' : 'dark'));
}

// Accent color cycling
const accentButtons = document.querySelectorAll('button[data-accent]');
function setAccent(name){
  root.dataset.accent = name;
  localStorage.setItem('accent', name);
}
accentButtons.forEach(btn => btn.addEventListener('click', () => setAccent(btn.dataset.accent)));

function initAccent(){
  const saved = localStorage.getItem('accent');
  if(saved){ setAccent(saved); }
}

initTheme();
initAccent();
