import { useEffect, useState } from 'react'
import heroImg from './assets/hero.png'
import './App.css'

const API_BASE = import.meta.env.VITE_API_BASE || 'http://localhost:3000'

const initialAuth = {
  token: localStorage.getItem('internconnect_token') || '',
  user: JSON.parse(localStorage.getItem('internconnect_user') || 'null'),
}

const statusOptions = ['APPLIED', 'UNDER_REVIEW', 'SHORTLISTED', 'REJECTED', 'SELECTED']

const styles = {
  primary:
    'inline-flex min-h-11 items-center justify-center rounded-lg bg-slate-950 px-5 py-2.5 text-sm font-semibold text-white shadow-lg shadow-slate-950/15 transition duration-200 hover:-translate-y-0.5 hover:bg-slate-800 focus:outline-none focus:ring-4 focus:ring-slate-300 disabled:cursor-not-allowed disabled:opacity-50 disabled:hover:translate-y-0',
  secondary:
    'inline-flex min-h-11 items-center justify-center rounded-lg border border-slate-200 bg-white px-5 py-2.5 text-sm font-semibold text-slate-700 shadow-sm transition duration-200 hover:-translate-y-0.5 hover:border-slate-300 hover:bg-slate-50 focus:outline-none focus:ring-4 focus:ring-slate-200',
  ghost:
    'inline-flex min-h-10 items-center justify-center rounded-lg px-3 py-2 text-sm font-semibold text-slate-600 transition duration-200 hover:bg-slate-100 hover:text-slate-950',
  panel:
    'rounded-2xl border border-white/70 bg-white/90 shadow-[0_18px_60px_rgba(15,23,42,0.08)] backdrop-blur-xl',
  input:
    'min-h-11 w-full rounded-lg border border-slate-200 bg-white px-3.5 py-2.5 text-sm text-slate-900 outline-none transition duration-200 placeholder:text-slate-400 focus:border-sky-500 focus:ring-4 focus:ring-sky-100',
}

async function apiRequest(path, { method = 'GET', token, body, isForm = false } = {}) {
  const headers = {}
  if (token) headers.Authorization = `Bearer ${token}`
  if (body && !isForm) headers['Content-Type'] = 'application/json'

  const response = await fetch(`${API_BASE}${path}`, {
    method,
    headers,
    body: body ? (isForm ? body : JSON.stringify(body)) : undefined,
  })
  if (response.status === 204) return null
  const data = await response.json().catch(() => null)
  if (!response.ok) throw new Error(data?.message || 'Request failed')
  return data
}

export default function App() {
  const [auth, setAuth] = useState(initialAuth)
  const [screen, setScreen] = useState(initialAuth.user ? 'dashboard' : 'home')
  const [toast, setToast] = useState('')

  useEffect(() => {
    if (!toast) return undefined
    const timer = window.setTimeout(() => setToast(''), 4200)
    return () => window.clearTimeout(timer)
  }, [toast])

  function saveAuth(data) {
    localStorage.setItem('internconnect_token', data.token)
    localStorage.setItem('internconnect_user', JSON.stringify(data))
    setAuth({ token: data.token, user: data })
    setScreen('dashboard')
  }

  function logout() {
    localStorage.removeItem('internconnect_token')
    localStorage.removeItem('internconnect_user')
    setAuth({ token: '', user: null })
    setScreen('home')
  }

  return (
    <div className="min-h-screen text-slate-950">
      {toast && (
        <div className="fixed right-5 top-5 z-50 rounded-xl border border-slate-700 bg-slate-950 px-4 py-3 text-sm font-semibold text-white shadow-2xl shadow-slate-950/25 transition">
          {toast}
        </div>
      )}
      <div className="grid min-h-screen grid-cols-1 lg:grid-cols-[300px_minmax(0,1fr)]">
        <Sidebar auth={auth} screen={screen} setScreen={setScreen} logout={logout} />
        <main className="min-w-0 px-4 py-5 sm:px-6 lg:px-8">
          {!auth.user && screen === 'home' && <Home setScreen={setScreen} />}
          {!auth.user && screen === 'login' && <Login saveAuth={saveAuth} setToast={setToast} setScreen={setScreen} />}
          {!auth.user && screen === 'register' && <Register setScreen={setScreen} setToast={setToast} />}
          {auth.user && <AuthedApp auth={auth} screen={screen} setScreen={setScreen} setToast={setToast} />}
        </main>
      </div>
    </div>
  )
}

function Sidebar({ auth, screen, setScreen, logout }) {
  const items = auth.user ? navForRole(auth.user.role) : [['home', 'Overview'], ['login', 'Sign in'], ['register', 'Create account']]

  return (
    <aside className="border-b border-white/60 bg-white/80 p-4 shadow-xl shadow-slate-200/50 backdrop-blur-xl lg:sticky lg:top-0 lg:h-screen lg:border-b-0 lg:border-r">
      <div className="flex h-full flex-col gap-5">
        <button className="flex items-center gap-3 rounded-2xl p-2 text-left transition hover:bg-slate-100" type="button" onClick={() => setScreen(auth.user ? 'dashboard' : 'home')}>
          <span className="grid h-12 w-12 place-items-center rounded-xl bg-slate-950 shadow-lg shadow-slate-950/15">
            <img src={heroImg} className="h-8 w-8 object-contain" alt="" />
          </span>
          <span>
            <strong className="block text-base font-black tracking-tight">InternConnect</strong>
            <small className="text-xs font-semibold uppercase tracking-wide text-slate-500">Industry workspace</small>
          </span>
        </button>

        <nav className="grid gap-1.5">
          {items.map(([id, label]) => (
            <button
              key={id}
              type="button"
              className={`rounded-xl px-3.5 py-3 text-left text-sm font-semibold transition duration-200 ${
                screen === id
                  ? 'bg-slate-950 text-white shadow-lg shadow-slate-950/15'
                  : 'text-slate-600 hover:bg-white hover:text-slate-950 hover:shadow-sm'
              }`}
              onClick={() => setScreen(id)}
            >
              {label}
            </button>
          ))}
        </nav>

        <div className="rounded-2xl border border-sky-100 bg-sky-50/80 p-4">
          <strong className="block text-sm font-black text-slate-900">{auth.user ? 'Secure session' : 'Real workflow'}</strong>
          <p className="mt-1 text-sm leading-6 text-slate-600">
            {auth.user ? 'JWT protected access with role-aware navigation.' : 'Registration creates an account; login issues the session.'}
          </p>
        </div>

        {auth.user && (
          <div className="mt-auto rounded-2xl border border-slate-200 bg-white p-4 shadow-sm">
            <span className="block truncate text-sm font-black">{auth.user.name}</span>
            <span className="mt-1 inline-flex rounded-full bg-slate-100 px-2.5 py-1 text-xs font-bold text-slate-600">{auth.user.role}</span>
            <button type="button" className={`${styles.secondary} mt-4 w-full`} onClick={logout}>Logout</button>
          </div>
        )}
      </div>
    </aside>
  )
}

function navForRole(role) {
  if (role === 'STUDENT') return [['dashboard', 'Dashboard'], ['internships', 'Find internships'], ['profile', 'Profile & resume'], ['applications', 'My applications'], ['notifications', 'Notifications'], ['messages', 'Messages']]
  if (role === 'COMPANY') return [['dashboard', 'Dashboard'], ['companyProfile', 'Company profile'], ['postInternship', 'Post internship'], ['manageInternships', 'Internships'], ['applicants', 'Applicant pipeline'], ['notifications', 'Notifications'], ['messages', 'Messages']]
  return [['dashboard', 'Dashboard'], ['users', 'Users'], ['reports', 'Reports'], ['notifications', 'Notifications'], ['messages', 'Messages']]
}

function Home({ setScreen }) {
  return (
    <section className="mx-auto grid min-h-[calc(100vh-2.5rem)] max-w-7xl items-center gap-10 py-8 lg:grid-cols-[minmax(0,1fr)_440px]">
      <div>
        <Badge>Internship operations platform</Badge>
        <h1 className="mt-5 max-w-4xl text-5xl font-black tracking-tight text-slate-950 sm:text-6xl lg:text-7xl">
          InternConnect
        </h1>
        <p className="mt-6 max-w-2xl text-lg leading-8 text-slate-600">
          A professional workspace for students, companies, and administrators to manage internship discovery,
          application pipelines, review decisions, interviews, notifications, and communication.
        </p>
        <div className="mt-8 flex flex-wrap gap-3">
          <button type="button" className={styles.primary} onClick={() => setScreen('register')}>Create account</button>
          <button type="button" className={styles.secondary} onClick={() => setScreen('login')}>Sign in</button>
        </div>
      </div>
      <div className={`${styles.panel} overflow-hidden p-5`}>
        <div className="rounded-2xl bg-slate-950 p-5 text-white">
          <div className="flex items-center justify-between">
            <img src={heroImg} className="h-12 w-12 object-contain" alt="" />
            <span className="rounded-full bg-white/10 px-3 py-1 text-xs font-bold">Live board</span>
          </div>
          <h2 className="mt-8 text-2xl font-black">Hiring activity</h2>
          <p className="mt-2 text-sm leading-6 text-slate-300">Pipeline metrics designed for repeated operational use.</p>
        </div>
        <div className="mt-4 grid gap-3">
          <MetricRow label="Active internships" value="128" tone="sky" />
          <MetricRow label="Candidates in review" value="312" tone="emerald" />
          <MetricRow label="Interviews scheduled" value="42" tone="amber" />
        </div>
      </div>
    </section>
  )
}

function Login({ saveAuth, setToast, setScreen }) {
  const [form, setForm] = useState({ email: '', password: '' })
  const [busy, setBusy] = useState(false)

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    try {
      saveAuth(await apiRequest('/api/auth/login', { method: 'POST', body: form }))
    } catch (error) {
      setToast(error.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <FormPage title="Sign in" subtitle="Use your registered credentials to enter the secure workspace." asideTitle="Access model" asideItems={['JWT is issued only after login', 'Routes are protected by role', 'Registration never auto-starts a session']} onSubmit={submit}>
      <Field label="Email address" type="email" autoComplete="email" placeholder="name@example.com" value={form.email} onChange={(email) => setForm({ ...form, email })} />
      <Field label="Password" type="password" autoComplete="current-password" placeholder="Enter your password" value={form.password} onChange={(password) => setForm({ ...form, password })} />
      <FormActions>
        <button className={styles.primary} disabled={busy}>{busy ? 'Signing in...' : 'Sign in'}</button>
        <button type="button" className={styles.ghost} onClick={() => setScreen('register')}>Create account</button>
      </FormActions>
    </FormPage>
  )
}

function Register({ setScreen, setToast }) {
  const [role, setRole] = useState('STUDENT')
  const [form, setForm] = useState({})
  const [busy, setBusy] = useState(false)
  const [createdAccount, setCreatedAccount] = useState(null)

  function update(key, value) {
    setForm((current) => ({ ...current, [key]: value }))
  }

  function switchRole(nextRole) {
    setRole(nextRole)
    setForm({})
    setCreatedAccount(null)
  }

  async function submit(event) {
    event.preventDefault()
    setBusy(true)
    const path = role === 'STUDENT' ? '/api/auth/register/student' : '/api/auth/register/company'
    try {
      const account = await apiRequest(path, { method: 'POST', body: form })
      setCreatedAccount(account)
      setToast(account.message || 'Account created. Please login to continue.')
    } catch (error) {
      setToast(error.message)
    } finally {
      setBusy(false)
    }
  }

  return (
    <FormPage
      title="Create account"
      subtitle="Create the profile first. For security, users sign in separately after registration."
      asideTitle="Onboarding sequence"
      asideItems={role === 'STUDENT'
        ? ['Register student identity', 'Login to start secure session', 'Complete skills and upload resume', 'Apply and track status']
        : ['Register company identity', 'Login to start secure session', 'Publish internships', 'Review and update candidates']}
      onSubmit={submit}
    >
      {createdAccount && (
        <div className="rounded-2xl border border-emerald-200 bg-emerald-50 p-4 text-emerald-950">
          <strong className="block text-sm font-black">{createdAccount.name} was registered successfully.</strong>
          <p className="mt-1 text-sm">Login is required before accessing the workspace.</p>
          <button type="button" className={`${styles.primary} mt-4 bg-emerald-700 hover:bg-emerald-800`} onClick={() => setScreen('login')}>Go to login</button>
        </div>
      )}

      <div className="grid grid-cols-2 gap-2 rounded-xl bg-slate-100 p-1">
        <button type="button" className={`rounded-lg px-4 py-2.5 text-sm font-black transition ${role === 'STUDENT' ? 'bg-white text-slate-950 shadow-sm' : 'text-slate-500 hover:text-slate-900'}`} onClick={() => switchRole('STUDENT')}>Student</button>
        <button type="button" className={`rounded-lg px-4 py-2.5 text-sm font-black transition ${role === 'COMPANY' ? 'bg-white text-slate-950 shadow-sm' : 'text-slate-500 hover:text-slate-900'}`} onClick={() => switchRole('COMPANY')}>Company</button>
      </div>

      {role === 'STUDENT' ? (
        <div className="grid gap-4 md:grid-cols-2">
          <Field label="Full name" placeholder="Ananya Sharma" value={form.name || ''} onChange={(value) => update('name', value)} />
          <Field label="Email address" type="email" autoComplete="email" placeholder="student@college.edu" value={form.email || ''} onChange={(value) => update('email', value)} />
          <Field label="Password" type="password" autoComplete="new-password" placeholder="Create a strong password" value={form.password || ''} onChange={(value) => update('password', value)} />
          <Field label="Phone number" placeholder="+91 98765 43210" value={form.phone || ''} onChange={(value) => update('phone', value)} />
          <Field label="College" placeholder="ABC Institute of Technology" value={form.college || ''} onChange={(value) => update('college', value)} />
          <Field label="Department" placeholder="Computer Science" value={form.department || ''} onChange={(value) => update('department', value)} />
        </div>
      ) : (
        <>
          <div className="grid gap-4 md:grid-cols-2">
            <Field label="Company name" placeholder="Acme Technologies" value={form.companyName || ''} onChange={(value) => update('companyName', value)} />
            <Field label="Official email" type="email" autoComplete="email" placeholder="hr@company.com" value={form.email || ''} onChange={(value) => update('email', value)} />
            <Field label="Password" type="password" autoComplete="new-password" placeholder="Create a strong password" value={form.password || ''} onChange={(value) => update('password', value)} />
            <Field label="Location" placeholder="Bengaluru, India" value={form.location || ''} onChange={(value) => update('location', value)} />
            <Field label="Website" placeholder="https://company.com" value={form.website || ''} onChange={(value) => update('website', value)} />
          </div>
          <TextArea label="Company overview" placeholder="Describe the company, teams, and internship culture." value={form.description || ''} onChange={(value) => update('description', value)} />
        </>
      )}

      <FormActions>
        <button className={styles.primary} disabled={busy || createdAccount}>{busy ? 'Creating...' : 'Create account'}</button>
        <button type="button" className={styles.ghost} onClick={() => setScreen('login')}>Already registered?</button>
      </FormActions>
    </FormPage>
  )
}

function AuthedApp({ auth, screen, setScreen, setToast }) {
  if (auth.user.role === 'STUDENT') return <StudentArea auth={auth} screen={screen} setScreen={setScreen} setToast={setToast} />
  if (auth.user.role === 'COMPANY') return <CompanyArea auth={auth} screen={screen} setToast={setToast} />
  return <AdminArea auth={auth} screen={screen} setToast={setToast} />
}

function StudentArea({ auth, screen, setScreen, setToast }) {
  const [applications, setApplications] = useState([])
  const [internships, setInternships] = useState([])
  const [profile, setProfile] = useState(null)

  useEffect(() => {
    loadStudentData(auth, setApplications, setProfile, setToast)
    apiRequest('/api/internships', { token: auth.token }).then(setInternships).catch((error) => setToast(error.message))
  }, [auth, setToast])

  if (screen === 'internships') return <InternshipSearch auth={auth} setToast={setToast} setApplications={setApplications} />
  if (screen === 'profile') return <StudentProfile key={profile?.studentId || 'student-profile'} auth={auth} profile={profile} setProfile={setProfile} setToast={setToast} />
  if (screen === 'applications') return <ApplicationList applications={applications} />
  if (screen === 'notifications') return <Notifications auth={auth} setToast={setToast} />
  if (screen === 'messages') return <Messages auth={auth} setToast={setToast} />

  return (
    <Dashboard title="Student dashboard" subtitle="Track profile readiness, applications, and internship opportunities.">
      <Stat label="Applications" value={applications.length} />
      <Stat label="Open internships" value={internships.length} />
      <Stat label="Resume status" value={profile?.resumeUrl ? 'Uploaded' : 'Pending'} />
      <div className={`${styles.panel} p-5`}>
        <div className="flex flex-wrap items-center justify-between gap-4">
          <div>
            <h3 className="text-lg font-black">Recommended next action</h3>
            <p className="mt-1 text-sm text-slate-500">{profile?.resumeUrl ? 'Browse internships and apply to matching roles.' : 'Upload your resume before applying to internships.'}</p>
          </div>
          <button type="button" className={styles.primary} onClick={() => setScreen(profile?.resumeUrl ? 'internships' : 'profile')}>
            {profile?.resumeUrl ? 'Browse internships' : 'Complete profile'}
          </button>
        </div>
      </div>
      <ApplicationList applications={applications.slice(0, 4)} compact />
    </Dashboard>
  )
}

async function loadStudentData(auth, setApplications, setProfile, setToast) {
  try {
    const [dashboard, profile] = await Promise.all([
      apiRequest('/api/student/dashboard', { token: auth.token }),
      apiRequest('/api/student/profile', { token: auth.token }),
    ])
    setApplications(dashboard)
    setProfile(profile)
  } catch (error) {
    setToast(error.message)
  }
}

function InternshipSearch({ auth, setToast, setApplications }) {
  const [filters, setFilters] = useState({ location: '', industryType: '', duration: '', minStipend: '' })
  const [items, setItems] = useState([])
  const [coverLetters, setCoverLetters] = useState({})

  useEffect(() => {
    let ignore = false
    apiRequest('/api/internships', { token: auth.token })
      .then((data) => {
        if (!ignore) setItems(data)
      })
      .catch((error) => setToast(error.message))
    return () => {
      ignore = true
    }
  }, [auth.token, setToast])

  async function search(event) {
    event.preventDefault()
    const params = new URLSearchParams()
    Object.entries(filters).forEach(([key, value]) => value && params.set(key, value))
    try {
      setItems(await apiRequest(`/api/internships?${params}`, { token: auth.token }))
    } catch (error) {
      setToast(error.message)
    }
  }

  async function apply(id) {
    const coverLetter = coverLetters[id]
    if (!coverLetter || coverLetter.trim().length < 20) {
      setToast('Add a short cover note before applying.')
      return
    }
    try {
      await apiRequest(`/api/applications/apply/${id}`, { method: 'POST', token: auth.token, body: { coverLetter } })
      setToast('Application submitted')
      setApplications(await apiRequest('/api/student/dashboard', { token: auth.token }))
    } catch (error) {
      setToast(error.message)
    }
  }

  return (
    <section className="space-y-6">
      <PageTitle title="Find internships" subtitle="Search, review details, add a cover note, and apply." />
      <form className={`${styles.panel} grid gap-4 p-5 lg:grid-cols-[repeat(4,minmax(0,1fr))_auto] lg:items-end`} onSubmit={search}>
        <Field label="Location" placeholder="Remote, Bengaluru..." value={filters.location} onChange={(value) => setFilters({ ...filters, location: value })} />
        <Field label="Industry" placeholder="Software, Design..." value={filters.industryType} onChange={(value) => setFilters({ ...filters, industryType: value })} />
        <Field label="Duration" placeholder="3 months" value={filters.duration} onChange={(value) => setFilters({ ...filters, duration: value })} />
        <Field label="Minimum stipend" type="number" placeholder="10000" value={filters.minStipend} onChange={(value) => setFilters({ ...filters, minStipend: value })} />
        <button className={styles.primary}>Search</button>
      </form>
      <div className="grid gap-5 xl:grid-cols-2">
        {items.map((item) => (
          <article className={`${styles.panel} overflow-hidden p-5 transition duration-200 hover:-translate-y-1 hover:shadow-2xl hover:shadow-slate-200`} key={item.internshipId}>
            <div className="flex flex-wrap items-start justify-between gap-3">
              <div>
                <Badge>{item.industryType}</Badge>
                <h3 className="mt-3 text-xl font-black">{item.title}</h3>
                <p className="mt-1 text-sm font-semibold text-slate-500">{item.companyName}</p>
              </div>
              <span className="rounded-full bg-emerald-50 px-3 py-1 text-xs font-black text-emerald-700">Open</span>
            </div>
            <p className="mt-4 line-clamp-3 text-sm leading-6 text-slate-600">{item.description}</p>
            <InfoGrid items={[['Location', item.location], ['Duration', item.duration], ['Stipend', item.stipend], ['Deadline', item.deadline]]} />
            <TextArea label="Cover note" placeholder="Why are you a strong fit for this internship?" value={coverLetters[item.internshipId] || ''} onChange={(value) => setCoverLetters({ ...coverLetters, [item.internshipId]: value })} />
            <button type="button" className={`${styles.primary} mt-4`} onClick={() => apply(item.internshipId)}>Submit application</button>
          </article>
        ))}
        {!items.length && <EmptyState text="No internships match the current search." />}
      </div>
    </section>
  )
}

function StudentProfile({ auth, profile, setProfile, setToast }) {
  const [form, setForm] = useState(profile || {})
  const [file, setFile] = useState(null)

  async function save(event) {
    event.preventDefault()
    try {
      setProfile(await apiRequest('/api/student/profile', { method: 'PUT', token: auth.token, body: form }))
      if (file) {
        const data = new FormData()
        data.append('file', file)
        setProfile(await apiRequest('/api/student/upload-resume', { method: 'POST', token: auth.token, body: data, isForm: true }))
      }
      setToast('Profile saved')
    } catch (error) {
      setToast(error.message)
    }
  }

  return (
    <FormPage title="Profile & resume" subtitle="Maintain accurate academic details and a resume for applications." asideTitle="Profile quality" asideItems={['Use a professional phone number', 'Add comma-separated technical skills', 'Upload resume in PDF format']} onSubmit={save}>
      <div className="grid gap-4 md:grid-cols-2">
        <Field label="Name" value={form.name || ''} onChange={(value) => setForm({ ...form, name: value })} />
        <Field label="Phone" value={form.phone || ''} onChange={(value) => setForm({ ...form, phone: value })} />
        <Field label="College" value={form.college || ''} onChange={(value) => setForm({ ...form, college: value })} />
        <Field label="Department" value={form.department || ''} onChange={(value) => setForm({ ...form, department: value })} />
      </div>
      <TextArea label="Skills" placeholder="Java, React, MySQL, UI design..." value={form.skills || ''} onChange={(value) => setForm({ ...form, skills: value })} />
      <label className="grid gap-2 text-sm font-bold text-slate-700">
        Resume PDF
        <input className={styles.input} type="file" accept="application/pdf" onChange={(event) => setFile(event.target.files[0])} />
      </label>
      <button className={styles.primary}>Save profile</button>
    </FormPage>
  )
}

function CompanyArea({ auth, screen, setToast }) {
  const [profile, setProfile] = useState(null)
  const [internships, setInternships] = useState([])
  const [applications, setApplications] = useState([])

  useEffect(() => {
    loadCompanyData(auth, setProfile, setInternships, setApplications, setToast)
  }, [auth, setToast])

  if (screen === 'companyProfile') return <CompanyProfile key={profile?.companyId || 'company-profile'} auth={auth} profile={profile} setProfile={setProfile} setToast={setToast} />
  if (screen === 'postInternship') return <PostInternship auth={auth} setInternships={setInternships} setToast={setToast} />
  if (screen === 'manageInternships') return <InternshipCards internships={internships} />
  if (screen === 'applicants') return <Applicants auth={auth} applications={applications} setApplications={setApplications} setToast={setToast} />
  if (screen === 'notifications') return <Notifications auth={auth} setToast={setToast} />
  if (screen === 'messages') return <Messages auth={auth} setToast={setToast} />

  return (
    <Dashboard title="Company dashboard" subtitle="Manage postings, applicants, and candidate decisions.">
      <Stat label="Posted internships" value={internships.length} />
      <Stat label="Applications" value={applications.length} />
      <Stat label="Company" value={profile?.companyName || 'Not set'} />
      <Pipeline applications={applications} />
    </Dashboard>
  )
}

async function loadCompanyData(auth, setProfile, setInternships, setApplications, setToast) {
  try {
    const [profile, internships, applications] = await Promise.all([
      apiRequest('/api/company/profile', { token: auth.token }),
      apiRequest('/api/company/internships', { token: auth.token }),
      apiRequest('/api/company/applications', { token: auth.token }),
    ])
    setProfile(profile)
    setInternships(internships)
    setApplications(applications)
  } catch (error) {
    setToast(error.message)
  }
}

function CompanyProfile({ auth, profile, setProfile, setToast }) {
  const [form, setForm] = useState(profile || {})

  async function save(event) {
    event.preventDefault()
    try {
      setProfile(await apiRequest('/api/company/profile', { method: 'PUT', token: auth.token, body: form }))
      setToast('Company profile saved')
    } catch (error) {
      setToast(error.message)
    }
  }

  return (
    <FormPage title="Company profile" subtitle="Keep company identity clear for students evaluating roles." asideTitle="Trust signals" asideItems={['Use official website and email', 'Describe teams and mentorship', 'Keep location accurate']} onSubmit={save}>
      <div className="grid gap-4 md:grid-cols-2">
        <Field label="Company name" value={form.companyName || ''} onChange={(value) => setForm({ ...form, companyName: value })} />
        <Field label="Location" value={form.location || ''} onChange={(value) => setForm({ ...form, location: value })} />
        <Field label="Website" value={form.website || ''} onChange={(value) => setForm({ ...form, website: value })} />
      </div>
      <TextArea label="Description" value={form.description || ''} onChange={(value) => setForm({ ...form, description: value })} />
      <button className={styles.primary}>Save company</button>
    </FormPage>
  )
}

function PostInternship({ auth, setInternships, setToast }) {
  const [form, setForm] = useState({ title: '', description: '', requirements: '', location: '', industryType: '', duration: '', stipend: '', deadline: '' })

  async function submit(event) {
    event.preventDefault()
    try {
      await apiRequest('/api/company/internship', { method: 'POST', token: auth.token, body: form })
      setInternships(await apiRequest('/api/company/internships', { token: auth.token }))
      setToast('Internship posted')
      setForm({ title: '', description: '', requirements: '', location: '', industryType: '', duration: '', stipend: '', deadline: '' })
    } catch (error) {
      setToast(error.message)
    }
  }

  return (
    <FormPage title="Post internship" subtitle="Publish a structured opportunity with requirements and deadline." asideTitle="Posting checklist" asideItems={['Clear title and skill requirements', 'Accurate stipend and duration', 'Deadline should be future dated']} onSubmit={submit}>
      <div className="grid gap-4 md:grid-cols-2">
        {['title', 'location', 'industryType', 'duration', 'stipend', 'deadline'].map((key) => (
          <Field key={key} label={labelize(key)} type={key === 'deadline' ? 'date' : key === 'stipend' ? 'number' : 'text'} value={form[key]} onChange={(value) => setForm({ ...form, [key]: value })} />
        ))}
      </div>
      <TextArea label="Description" value={form.description} onChange={(value) => setForm({ ...form, description: value })} />
      <TextArea label="Requirements" value={form.requirements} onChange={(value) => setForm({ ...form, requirements: value })} />
      <button className={styles.primary}>Post internship</button>
    </FormPage>
  )
}

function Applicants({ auth, applications, setApplications, setToast }) {
  async function update(applicationId, status) {
    try {
      await apiRequest('/api/company/application/status', { method: 'PUT', token: auth.token, body: { applicationId, status } })
      setApplications(await apiRequest('/api/company/applications', { token: auth.token }))
      setToast('Application updated')
    } catch (error) {
      setToast(error.message)
    }
  }

  return (
    <section className="space-y-6">
      <PageTitle title="Applicant pipeline" subtitle="Review applications and update status with notifications." />
      <div className={`${styles.panel} overflow-hidden`}>
        {applications.map((app) => (
          <div className="grid gap-3 border-b border-slate-100 p-4 last:border-0 lg:grid-cols-[1fr_1.2fr_auto_180px] lg:items-center" key={app.applicationId}>
            <strong>{app.studentName}</strong>
            <span className="text-sm text-slate-600">{app.internshipTitle}</span>
            <StatusPill status={app.status} />
            <select className={styles.input} value={app.status} onChange={(event) => update(app.applicationId, event.target.value)}>
              {statusOptions.map((status) => <option key={status}>{status}</option>)}
            </select>
          </div>
        ))}
        {!applications.length && <EmptyState text="No applications received yet." />}
      </div>
    </section>
  )
}

function AdminArea({ auth, screen, setToast }) {
  const [analytics, setAnalytics] = useState(null)
  const [users, setUsers] = useState([])

  useEffect(() => {
    Promise.all([apiRequest('/api/admin/analytics', { token: auth.token }), apiRequest('/api/admin/users', { token: auth.token })])
      .then(([analyticsData, userData]) => {
        setAnalytics(analyticsData)
        setUsers(userData)
      })
      .catch((error) => setToast(error.message))
  }, [auth, setToast])

  async function block(id) {
    try {
      await apiRequest(`/api/admin/user/${id}/block`, { method: 'PUT', token: auth.token })
      setUsers(await apiRequest('/api/admin/users', { token: auth.token }))
    } catch (error) {
      setToast(error.message)
    }
  }

  if (screen === 'users') {
    return (
      <section className="space-y-6">
        <PageTitle title="Users" subtitle="Manage platform accounts and access status." />
        <div className={`${styles.panel} overflow-hidden`}>
          {users.map((user) => (
            <div className="grid gap-3 border-b border-slate-100 p-4 last:border-0 lg:grid-cols-[1fr_1.4fr_auto_120px] lg:items-center" key={user.id}>
              <strong>{user.name}</strong>
              <span className="text-sm text-slate-600">{user.email}</span>
              <Badge>{user.role}</Badge>
              <button type="button" className={styles.secondary} onClick={() => block(user.id)} disabled={!user.active}>{user.active ? 'Block' : 'Blocked'}</button>
            </div>
          ))}
        </div>
      </section>
    )
  }
  if (screen === 'reports') return <Dashboard title="Reports" subtitle="Reported content queue."><EmptyState text="No reports currently." /></Dashboard>
  if (screen === 'notifications') return <Notifications auth={auth} setToast={setToast} />
  if (screen === 'messages') return <Messages auth={auth} setToast={setToast} />

  return (
    <Dashboard title="Admin dashboard" subtitle="Platform activity and operating metrics.">
      <Stat label="Students" value={analytics?.totalStudents || 0} />
      <Stat label="Companies" value={analytics?.totalCompanies || 0} />
      <Stat label="Internships" value={analytics?.totalInternships || 0} />
      <Stat label="Applications" value={analytics?.totalApplications || 0} />
    </Dashboard>
  )
}

function Notifications({ auth, setToast }) {
  const [items, setItems] = useState([])
  useEffect(() => {
    apiRequest('/api/notifications', { token: auth.token }).then(setItems).catch((error) => setToast(error.message))
  }, [auth, setToast])
  return (
    <section className="space-y-6">
      <PageTitle title="Notifications" subtitle="Recent application and interview updates." />
      <div className="grid gap-3">
        {items.map((item) => (
          <article className={`${styles.panel} p-4`} key={item.notificationId}>
            <p className="font-semibold text-slate-800">{item.message}</p>
            <span className="mt-2 block text-xs font-semibold text-slate-400">{new Date(item.createdAt).toLocaleString()}</span>
          </article>
        ))}
        {!items.length && <EmptyState text="No notifications yet." />}
      </div>
    </section>
  )
}

function Messages({ auth, setToast }) {
  const [receiverId, setReceiverId] = useState('')
  const [content, setContent] = useState('')
  const [conversation, setConversation] = useState([])

  async function send(event) {
    event.preventDefault()
    try {
      await apiRequest('/api/messages', { method: 'POST', token: auth.token, body: { receiverId: Number(receiverId), content } })
      setContent('')
      setConversation(await apiRequest(`/api/messages/conversation/${receiverId}`, { token: auth.token }))
    } catch (error) {
      setToast(error.message)
    }
  }

  return (
    <FormPage title="Messages" subtitle="Send direct messages between students and companies." asideTitle="Conversation rule" asideItems={['Use the receiver user ID', 'Messages are stored as chat history', 'Receiver receives an in-app notification']} onSubmit={send}>
      <Field label="Receiver User ID" type="number" value={receiverId} onChange={setReceiverId} />
      <TextArea label="Message" value={content} onChange={setContent} />
      <button className={styles.primary}>Send message</button>
      <div className="grid gap-3">
        {conversation.map((message) => (
          <article className="rounded-2xl border border-slate-100 bg-slate-50 p-4" key={message.messageId}>
            <strong className="text-sm">{message.senderName}</strong>
            <p className="mt-1 text-sm text-slate-600">{message.content}</p>
          </article>
        ))}
      </div>
    </FormPage>
  )
}

function InternshipCards({ internships }) {
  return (
    <section className="space-y-6">
      <PageTitle title="Internships" subtitle="Published opportunities from your company." />
      <div className="grid gap-5 xl:grid-cols-2">
        {internships.map((item) => (
          <article className={`${styles.panel} p-5`} key={item.internshipId}>
            <Badge>{item.industryType}</Badge>
            <h3 className="mt-3 text-xl font-black">{item.title}</h3>
            <p className="mt-2 text-sm leading-6 text-slate-600">{item.description}</p>
            <InfoGrid items={[['Location', item.location], ['Deadline', item.deadline], ['Duration', item.duration], ['Stipend', item.stipend]]} />
          </article>
        ))}
        {!internships.length && <EmptyState text="No internships posted yet." />}
      </div>
    </section>
  )
}

function ApplicationList({ applications, compact = false }) {
  return (
    <div className={`grid gap-3 ${compact ? 'max-w-4xl' : ''}`}>
      {applications.map((app) => (
        <article className={`${styles.panel} flex flex-wrap items-center justify-between gap-3 p-4`} key={app.applicationId}>
          <div>
            <h3 className="font-black">{app.internshipTitle}</h3>
            <p className="mt-1 text-sm text-slate-500">{app.companyName || app.studentName}</p>
          </div>
          <StatusPill status={app.status} />
        </article>
      ))}
      {!applications.length && <EmptyState text="No applications yet." />}
    </div>
  )
}

function Pipeline({ applications }) {
  const counts = statusOptions.map((status) => [status, applications.filter((app) => app.status === status).length])
  return (
    <div className={`${styles.panel} p-5`}>
      <h3 className="text-lg font-black">Application pipeline</h3>
      <div className="mt-4 grid gap-3 sm:grid-cols-5">
        {counts.map(([status, count]) => (
          <div className="rounded-xl bg-slate-50 p-4" key={status}>
            <StatusPill status={status} />
            <strong className="mt-3 block text-2xl">{count}</strong>
          </div>
        ))}
      </div>
    </div>
  )
}

function Dashboard({ title, subtitle, children }) {
  const childrenArray = Array.isArray(children) ? children : [children]
  const stats = childrenArray.filter((child) => child?.type === Stat)
  const rest = childrenArray.filter((child) => child?.type !== Stat)
  return (
    <section className="space-y-6">
      <PageTitle title={title} subtitle={subtitle} />
      <div className="grid gap-4 md:grid-cols-2 xl:grid-cols-4">{stats}</div>
      <div className="grid gap-5">{rest}</div>
    </section>
  )
}

function Stat({ label, value }) {
  return (
    <article className={`${styles.panel} p-5 transition duration-200 hover:-translate-y-1 hover:shadow-2xl hover:shadow-slate-200`}>
      <span className="text-xs font-black uppercase tracking-wide text-slate-400">{label}</span>
      <strong className="mt-3 block text-3xl font-black text-slate-950">{value}</strong>
    </article>
  )
}

function FormPage({ title, subtitle, asideTitle, asideItems = [], onSubmit, children }) {
  return (
    <section className="mx-auto max-w-6xl space-y-6">
      <PageTitle title={title} subtitle={subtitle} />
      <div className="grid gap-5 lg:grid-cols-[minmax(0,1fr)_320px]">
        <form className={`${styles.panel} grid gap-5 p-5 sm:p-6`} onSubmit={onSubmit}>{children}</form>
        <aside className={`${styles.panel} h-max p-5`}>
          <Badge>Workflow</Badge>
          <h3 className="mt-4 text-lg font-black">{asideTitle || 'Guidance'}</h3>
          <div className="mt-4 grid gap-3">
            {asideItems.map((item, index) => (
              <div className="flex gap-3 rounded-xl bg-slate-50 p-3" key={item}>
                <span className="grid h-7 w-7 shrink-0 place-items-center rounded-full bg-slate-950 text-xs font-black text-white">{index + 1}</span>
                <p className="text-sm font-semibold leading-6 text-slate-600">{item}</p>
              </div>
            ))}
          </div>
        </aside>
      </div>
    </section>
  )
}

function PageTitle({ title, subtitle }) {
  return (
    <header>
      <Badge>InternConnect</Badge>
      <h2 className="mt-3 text-3xl font-black tracking-tight text-slate-950 sm:text-4xl">{title}</h2>
      <p className="mt-2 max-w-3xl text-sm leading-6 text-slate-600 sm:text-base">{subtitle}</p>
    </header>
  )
}

function Field({ label, value, onChange, type = 'text', placeholder = '', autoComplete }) {
  return (
    <label className="grid gap-2 text-sm font-bold text-slate-700">
      {label}
      <input className={styles.input} type={type} value={value} placeholder={placeholder} autoComplete={autoComplete} onChange={(event) => onChange(event.target.value)} required />
    </label>
  )
}

function TextArea({ label, value, onChange, placeholder = '' }) {
  return (
    <label className="grid gap-2 text-sm font-bold text-slate-700">
      {label}
      <textarea className={`${styles.input} min-h-32 resize-y leading-6`} value={value} placeholder={placeholder} onChange={(event) => onChange(event.target.value)} />
    </label>
  )
}

function FormActions({ children }) {
  return <div className="flex flex-wrap items-center gap-3 border-t border-slate-100 pt-5">{children}</div>
}

function Badge({ children }) {
  return <span className="inline-flex w-max rounded-full border border-sky-100 bg-sky-50 px-3 py-1 text-xs font-black uppercase tracking-wide text-sky-700">{children}</span>
}

function StatusPill({ status }) {
  const tones = {
    APPLIED: 'bg-slate-100 text-slate-700',
    UNDER_REVIEW: 'bg-sky-100 text-sky-700',
    SHORTLISTED: 'bg-amber-100 text-amber-800',
    REJECTED: 'bg-rose-100 text-rose-700',
    SELECTED: 'bg-emerald-100 text-emerald-700',
  }
  return <span className={`w-max rounded-full px-3 py-1 text-xs font-black ${tones[status] || tones.APPLIED}`}>{status}</span>
}

function MetricRow({ label, value, tone }) {
  const tones = {
    sky: 'bg-sky-50 text-sky-700',
    emerald: 'bg-emerald-50 text-emerald-700',
    amber: 'bg-amber-50 text-amber-700',
  }
  return (
    <div className="flex items-center justify-between rounded-2xl border border-slate-100 bg-white p-4">
      <span className="text-sm font-bold text-slate-500">{label}</span>
      <strong className={`rounded-xl px-3 py-1.5 text-lg font-black ${tones[tone]}`}>{value}</strong>
    </div>
  )
}

function InfoGrid({ items }) {
  return (
    <dl className="mt-5 grid gap-3 sm:grid-cols-2">
      {items.map(([label, value]) => (
        <div className="rounded-xl bg-slate-50 p-3" key={label}>
          <dt className="text-xs font-black uppercase tracking-wide text-slate-400">{label}</dt>
          <dd className="mt-1 text-sm font-bold text-slate-800">{value}</dd>
        </div>
      ))}
    </dl>
  )
}

function EmptyState({ text }) {
  return <div className="rounded-2xl border border-dashed border-slate-300 bg-white/70 p-8 text-center text-sm font-semibold text-slate-500">{text}</div>
}

function labelize(value) {
  return value.replace(/([A-Z])/g, ' $1').replace(/^./, (letter) => letter.toUpperCase())
}
