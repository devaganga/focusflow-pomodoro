import React, { useEffect, useMemo, useRef, useState } from 'react';
import { CheckCircle2, Circle, Coffee, Flame, Pause, Play, Plus, Timer, Trash2 } from 'lucide-react';
import { api } from './api.js';

const FOCUS_MIN = 25;
const BREAK_MIN = 5;

function fmt(sec) {
  const m = Math.floor(sec / 60);
  const s = sec % 60;
  return `${String(m).padStart(2, '0')}:${String(s).padStart(2, '0')}`;
}

function TimerCard({ activeTask, onSessionDone }) {
  const [mode, setMode] = useState('FOCUS');
  const [secondsLeft, setSecondsLeft] = useState(FOCUS_MIN * 60);
  const [running, setRunning] = useState(false);
  const startedAt = useRef(null);

  const total = (mode === 'FOCUS' ? FOCUS_MIN : BREAK_MIN) * 60;

  useEffect(() => {
    if (!running) return;
    const t = setInterval(() => setSecondsLeft((s) => s - 1), 1000);
    return () => clearInterval(t);
  }, [running]);

  useEffect(() => {
    if (secondsLeft > 0) return;
    setRunning(false);
    const ended = new Date();
    api.logSession({
      taskId: mode === 'FOCUS' ? activeTask?.id ?? null : null,
      type: mode,
      startedAt: startedAt.current ?? new Date(ended.getTime() - total * 1000).toISOString().slice(0, 19),
      endedAt: ended.toISOString().slice(0, 19),
    }).then(() => {
      onSessionDone();
      const next = mode === 'FOCUS' ? 'SHORT_BREAK' : 'FOCUS';
      setMode(next);
      setSecondsLeft((next === 'FOCUS' ? FOCUS_MIN : BREAK_MIN) * 60);
    }).catch(console.error);
  }, [secondsLeft]); // eslint-disable-line

  const start = () => {
    startedAt.current = new Date().toISOString().slice(0, 19);
    setRunning(true);
  };
  const reset = () => { setRunning(false); setSecondsLeft(total); };

  return (
    <div className="card timer-card">
      <div className="timer-mode">
        <button className={`chip ${mode === 'FOCUS' ? 'on' : ''}`} onClick={() => { setMode('FOCUS'); setSecondsLeft(FOCUS_MIN * 60); setRunning(false); }}><Timer size={13} /> Focus {FOCUS_MIN}m</button>
        <button className={`chip ${mode !== 'FOCUS' ? 'on' : ''}`} onClick={() => { setMode('SHORT_BREAK'); setSecondsLeft(BREAK_MIN * 60); setRunning(false); }}><Coffee size={13} /> Break {BREAK_MIN}m</button>
      </div>
      <div className="timer-face">{fmt(Math.max(0, secondsLeft))}</div>
      <div className="progress-track"><div className="progress-fill" style={{ width: `${(1 - secondsLeft / total) * 100}%` }} /></div>
      <div className="timer-actions">
        {running
          ? <button className="btn" onClick={() => setRunning(false)}><Pause size={15} /> Pause</button>
          : <button className="btn btn-primary" onClick={start}><Play size={15} /> Start</button>}
        <button className="btn" onClick={reset}>Reset</button>
      </div>
      {activeTask && <p className="muted">Focusing on: <strong>{activeTask.title}</strong></p>}
    </div>
  );
}

function TaskList({ tasks, reload, onPick, activeTaskId }) {
  const [draft, setDraft] = useState('');

  const add = async () => {
    if (!draft.trim()) return;
    await api.createTask({ title: draft.trim() });
    setDraft('');
    reload();
  };

  return (
    <div className="card">
      <h3>Tasks</h3>
      <ul className="task-list">
        {tasks.map((t) => (
          <li key={t.id} className={`task ${t.status === 'DONE' ? 'done' : ''} ${activeTaskId === t.id ? 'picked' : ''}`}>
            <button className="check" onClick={() => api.setTaskStatus(t.id, t.status === 'DONE' ? 'TODO' : 'DONE').then(reload)}>
              {t.status === 'DONE' ? <CheckCircle2 size={18} /> : <Circle size={18} />}
            </button>
            <span className="task-title" onClick={() => onPick(t)}>{t.title}</span>
            <span className={`pill p-${t.priority?.toLowerCase()}`}>{t.priority}</span>
            <span className="muted">{t.completedPomodoros}/{t.estimatedPomodoros} 🍅</span>
            <button className="icon" onClick={() => api.deleteTask(t.id).then(reload)}><Trash2 size={14} /></button>
          </li>
        ))}
      </ul>
      <div className="row">
        <input value={draft} placeholder="New task…" onChange={(e) => setDraft(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && add()} />
        <button className="btn" onClick={add}><Plus size={15} /> Add</button>
      </div>
    </div>
  );
}

function Goals({ goals, reload }) {
  const [draft, setDraft] = useState('');
  return (
    <div className="card">
      <h3>Focus Goals</h3>
      <ul className="task-list">
        {goals.map((g) => (
          <li key={g.id} className={`task ${g.done ? 'done' : ''}`}>
            <button className="check" onClick={() => api.toggleGoal(g.id).then(reload)}>
              {g.done ? <CheckCircle2 size={18} /> : <Circle size={18} />}
            </button>
            <span className="task-title">{g.title}</span>
            <span className="muted">{g.period} · {g.targetMinutes}m</span>
            <button className="icon" onClick={() => api.deleteGoal(g.id).then(reload)}><Trash2 size={14} /></button>
          </li>
        ))}
      </ul>
      <div className="row">
        <input value={draft} placeholder="New goal…" onChange={(e) => setDraft(e.target.value)} onKeyDown={(e) => e.key === 'Enter' && draft.trim() && api.createGoal({ title: draft.trim() }).then(() => { setDraft(''); reload(); })} />
        <button className="btn" onClick={() => draft.trim() && api.createGoal({ title: draft.trim() }).then(() => { setDraft(''); reload(); })}><Plus size={15} /> Add</button>
      </div>
    </div>
  );
}

export default function App() {
  const [tasks, setTasks] = useState([]);
  const [goals, setGoals] = useState([]);
  const [stats, setStats] = useState(null);
  const [activeTask, setActiveTask] = useState(null);
  const [err, setErr] = useState('');

  const reload = () => {
    Promise.all([api.tasks(), api.goals(), api.stats()])
      .then(([t, g, s]) => { setTasks(t); setGoals(g); setStats(s); })
      .catch(() => setErr('Backend not reachable — is Spring Boot running on :8080?'));
  };
  useEffect(reload, []);

  const week = stats?.last7Days ?? {};
  const maxMin = Math.max(1, ...Object.values(week));

  return (
    <div className="app">
      <header>
        <h1><Flame size={24} /> FocusFlow</h1>
        <p className="muted">Tasks, pomodoros and focus streaks — powered by a Spring Boot API.</p>
      </header>
      {err && <div className="banner">{err}</div>}

      <div className="stats">
        <div className="stat"><span className="num">{stats?.focusMinutesToday ?? 0}m</span><span>focus today</span></div>
        <div className="stat"><span className="num">{stats?.focusMinutesThisWeek ?? 0}m</span><span>this week</span></div>
        <div className="stat"><span className="num">{stats?.sessionsToday ?? 0}</span><span>sessions today</span></div>
        <div className="stat"><span className="num">{stats?.currentStreakDays ?? 0}d</span><span>streak</span></div>
        <div className="stat"><span className="num">{stats?.tasksDone ?? 0}/{Number(stats?.tasksDone ?? 0) + Number(stats?.tasksOpen ?? 0)}</span><span>tasks done</span></div>
      </div>

      <div className="layout">
        <TimerCard activeTask={activeTask} onSessionDone={reload} />
        <TaskList tasks={tasks} reload={reload} onPick={setActiveTask} activeTaskId={activeTask?.id} />
      </div>

      <div className="layout">
        <Goals goals={goals} reload={reload} />
        <div className="card">
          <h3>Last 7 days — focus minutes</h3>
          <div className="bars">
            {Object.entries(week).map(([d, m]) => (
              <div key={d} className="bar-col" title={`${d}: ${m}m`}>
                <div className="bar" style={{ height: `${(m / maxMin) * 100}%` }} />
                <span>{d.slice(8)}</span>
              </div>
            ))}
          </div>
        </div>
      </div>
    </div>
  );
}
