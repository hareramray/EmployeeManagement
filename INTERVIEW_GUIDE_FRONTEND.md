# 🎯 Frontend Interview Guide — Employee Management System
## React 19 · Vite 8 · Axios · React Router 7 · JWT

> Comprehensive interview prep: **Basic → Intermediate → Advanced → Expert**

---

## 🟢 Level 1 — Basic (Junior Developer)

### React Fundamentals

**Q1: What is React and why was it chosen for this project?**
> React is a component-based UI library for building SPAs. Chosen for its virtual DOM (fast updates), declarative syntax (JSX), large ecosystem, and React 19's improvements.

**Q2: What is JSX?**
> JavaScript XML — lets you write HTML-like syntax in JavaScript. `<button onClick={handleClick}>Save</button>` compiles to `React.createElement()` calls via Babel/SWC.

**Q3: What is Vite and why use it over Create React App?**
> Vite is a next-gen build tool. Faster than CRA because:
> - Uses native ES modules for dev (no bundling)
> - HMR (Hot Module Replacement) is near-instant
> - Rollup-based production builds
> - Configured in `vite.config.js` with just `plugins: [react()]`

**Q4: What is the entry point of this React app?**
> `main.jsx` renders `<App />` into `document.getElementById('root')` using `createRoot()` (React 18+ API). Wrapped in `<StrictMode>` for development warnings.

**Q5: What are React hooks? Which ones are used in this project?**
> Hooks let you use state and lifecycle in functional components:
> - `useState` — local state (form fields, loading, error, employees list)
> - `useEffect` — side effects (fetch employees on mount)
> - `useNavigate` — programmatic navigation (redirect after login)

**Q6: Explain `useState` with an example from `LoginPage`.**
> ```jsx
> const [username, setUsername] = useState('');
> const [loading, setLoading] = useState(false);
> ```
> `username` is the current value, `setUsername` updates it. Initial value is `''`. When `setUsername('admin')` is called, React re-renders the component.

**Q7: How does `useEffect` work in `EmployeesPage`?**
> ```jsx
> useEffect(() => {
>   fetchEmployees();
> }, []);
> ```
> The empty dependency array `[]` means it runs **once** after the first render (like `componentDidMount`). It fetches all employees from the API.

**Q8: What is conditional rendering? Show examples from this project.**
> - `{error && <div className="alert alert-error">{error}</div>}` — shows error only when truthy
> - `{loading ? 'Signing in...' : 'Sign In'}` — ternary for button text
> - `{showForm && (<div className="modal-overlay">...</div>)}` — modal toggle
> - `{employees.length === 0 ? <EmptyState/> : <Table/>}` — empty vs data

**Q9: How does `map()` render the employee table?**
> ```jsx
> {employees.map((emp) => (
>   <tr key={emp.id}>
>     <td>{emp.name}</td>
>     ...
>   </tr>
> ))}
> ```
> `key={emp.id}` is required for React's reconciliation algorithm to efficiently update the DOM.

**Q10: Why is the `key` prop important in lists?**
> React uses keys to identify which items changed, were added, or removed. Without unique keys, React re-renders the entire list. Using `emp.id` (stable, unique) is correct. Using array index is bad because it changes on reorder/delete.

---

### Components & Props

**Q11: What components exist in this project and what's their responsibility?**
> | Component | Purpose |
> |-----------|---------|
> | `App` | Root — routing setup with `BrowserRouter` |
> | `ProtectedRoute` | Auth guard — redirects to `/login` if no token |
> | `Navbar` | Top navigation bar with user info + logout |
> | `LoginPage` | Login form with API call |
> | `RegisterPage` | Registration form with redirect |
> | `EmployeesPage` | Full CRUD — table, modal form, add/edit/delete |

**Q12: How does `ProtectedRoute` work?**
> ```jsx
> function ProtectedRoute({ children }) {
>   const token = localStorage.getItem('token');
>   if (!token) return <Navigate to="/login" replace />;
>   return <><Navbar /><main>{children}</main></>;
> }
> ```
> Checks localStorage for JWT. No token → redirect. Has token → render Navbar + child component.

**Q13: What is `children` prop?**
> Special prop containing nested elements. In `<ProtectedRoute><EmployeesPage /></ProtectedRoute>`, `EmployeesPage` is the `children`.

**Q14: How does the form state work in `EmployeesPage`?**
> ```jsx
> const [form, setForm] = useState({ name: '', email: '', department: '', salary: '' });
> // Update one field:
> setForm({ ...form, name: e.target.value });
> ```
> Spread operator `...form` copies existing state, then overwrites one field. This is immutable state update.

---

## 🟡 Level 2 — Intermediate

### React Router

**Q15: How is routing configured in `App.jsx`?**
> ```jsx
> <BrowserRouter>
>   <Routes>
>     <Route path="/login" element={<LoginPage />} />
>     <Route path="/register" element={<RegisterPage />} />
>     <Route path="/employees" element={<ProtectedRoute><EmployeesPage /></ProtectedRoute>} />
>     <Route path="*" element={<Navigate to="/login" replace />} />
>   </Routes>
> </BrowserRouter>
> ```
> React Router 7 uses `<Routes>` (not `<Switch>`). `path="*"` is a catch-all redirect.

**Q16: What's the difference between `useNavigate` and `<Navigate />`?**
> - `useNavigate()` — imperative (in event handlers): `navigate('/employees')`
> - `<Navigate to="/login" replace />` — declarative (in JSX render)
> Both used in this project. `replace` prevents back button from returning.

**Q17: What does `replace` prop do on `<Navigate>`?**
> Replaces the current entry in history stack. Without it, pressing Back would return to the unauthorized page, causing a redirect loop.

### Axios & API Layer

**Q18: How is the Axios instance configured in `axios.js`?**
> ```jsx
> const api = axios.create({
>   baseURL: 'http://localhost:8080/api',
>   headers: { 'Content-Type': 'application/json' },
> });
> ```
> Creates a reusable instance with base URL and default headers. All API calls use `api.get()`, `api.post()`, etc.

**Q19: Explain the request interceptor.**
> ```jsx
> api.interceptors.request.use((config) => {
>   const token = localStorage.getItem('token');
>   if (token) config.headers.Authorization = `Bearer ${token}`;
>   return config;
> });
> ```
> Runs before every request. Automatically attaches JWT from localStorage. No need to manually add auth headers.

**Q20: Explain the response interceptor.**
> ```jsx
> api.interceptors.response.use(
>   (response) => response,
>   (error) => {
>     if (error.response?.status === 401) {
>       localStorage.removeItem('token');
>       localStorage.removeItem('user');
>       window.location.href = '/login';
>     }
>     return Promise.reject(error);
>   }
> );
> ```
> On `401 Unauthorized`: clears stored credentials and redirects to login. Handles expired/invalid tokens globally.

**Q21: Why use `window.location.href` instead of `useNavigate()` in the interceptor?**
> Interceptors run outside React components — hooks like `useNavigate()` can only be used inside components. `window.location.href` forces a full page reload, which also clears any stale React state.

### Forms & State Management

**Q22: How does the create/edit modal work?**
> - `showForm` state toggles modal visibility
> - `editing` state holds the employee ID being edited (null for create)
> - `handleEdit(emp)` populates form with existing data + sets `editing = emp.id`
> - `handleSubmit` checks `editing`: truthy → `PUT /employees/{id}`, falsy → `POST /employees`
> - `resetForm()` clears form, sets editing to null, hides modal

**Q23: How is form submission handled?**
> ```jsx
> const handleSubmit = async (e) => {
>   e.preventDefault();
>   const payload = { ...form, salary: parseFloat(form.salary) };
>   if (editing) {
>     await api.put(`/employees/${editing}`, payload);
>   } else {
>     await api.post('/employees', payload);
>   }
>   resetForm();
>   fetchEmployees();
> };
> ```
> `e.preventDefault()` stops page reload. Salary is parsed to number. After success, form resets and data refreshes.

**Q24: How are validation errors displayed?**
> ```jsx
> } catch (err) {
>   const msg = err.response?.data;
>   if (typeof msg === 'object') {
>     setError(Object.values(msg).join(', '));
>   } else {
>     setError(msg?.message || 'Operation failed');
>   }
> }
> ```
> Backend returns field errors as `{field: message}` object or `{message: "..."}`. Frontend joins field errors with commas for display.

**Q25: How does delete confirmation work?**
> ```jsx
> const handleDelete = async (id) => {
>   if (!window.confirm('Are you sure?')) return;
>   await api.delete(`/employees/${id}`);
>   fetchEmployees();
> };
> ```
> Native `window.confirm()` dialog. If cancelled, returns early. On confirm, API call + refresh.

---

## 🔴 Level 3 — Advanced (Senior Developer)

### Authentication Architecture

**Q26: What are the security implications of storing JWT in localStorage?**
> **Vulnerability**: XSS attacks can read localStorage. If malicious script runs on the page, it can steal the token.
> **Mitigations**:
> - Use HttpOnly cookies (not accessible via JS)
> - Implement Content Security Policy headers
> - Sanitize all user inputs
> - Use short token expiry + refresh tokens

**Q27: How would you implement refresh tokens?**
> 1. Backend issues access token (15min) + refresh token (7 days)
> 2. Store refresh token in HttpOnly cookie
> 3. Store access token in memory (not localStorage)
> 4. Axios interceptor detects 401 → calls `/api/auth/refresh` with cookie
> 5. Server validates refresh token → issues new access token
> 6. Original request is retried with new token

**Q28: What's wrong with the current `ProtectedRoute` implementation?**
> It only checks if a token **exists** in localStorage, not if it's **valid**. An expired/tampered token would pass the guard but fail API calls (401). Better approach:
> - Decode the JWT client-side, check expiry
> - Or make a `/api/auth/verify` call on initial load
> - Use React Context to manage auth state globally

### Performance

**Q29: What causes unnecessary re-renders in `EmployeesPage`?**
> - `setForm({ ...form, field: value })` creates a new object on every keystroke
> - `fetchEmployees()` after every CRUD operation re-renders the entire table
> - Inline arrow functions `onClick={() => handleEdit(emp)}` create new references each render
> - **Fix**: `useCallback`, `React.memo`, pagination, optimistic updates

**Q30: How would you optimize the employee table for 10,000 rows?**
> 1. **Server-side pagination** — `GET /api/employees?page=0&size=20`
> 2. **Virtual scrolling** — libraries like `react-window` or `@tanstack/virtual`
> 3. **Debounced search/filter** — avoid re-fetching on every keystroke
> 4. **Memoization** — `React.memo` on table rows, `useMemo` on sorted/filtered data

**Q31: Why is `fetchEmployees()` called after every CRUD operation?**
> Simple approach to ensure data consistency — re-fetch the entire list. For better UX:
> - **Optimistic updates**: Update local state immediately, revert on error
> - **Cache invalidation**: Use React Query/SWR for automatic cache management
> - **Partial updates**: Insert/update the specific item in the local array

### State Management

**Q32: This project uses local state only. When would you need global state?**
> When:
> - Multiple components need auth state (currently duplicated with `localStorage`)
> - Complex forms span multiple pages
> - Shared data like notifications, theme, user preferences
> Options: React Context, Zustand, Redux Toolkit, Jotai

**Q33: How would you implement React Context for auth?**
> ```jsx
> const AuthContext = createContext(null);
> function AuthProvider({ children }) {
>   const [user, setUser] = useState(null);
>   const login = (token, userData) => { ... };
>   const logout = () => { ... };
>   return <AuthContext.Provider value={{ user, login, logout }}>{children}</AuthContext.Provider>;
> }
> // Usage: const { user, logout } = useContext(AuthContext);
> ```

### Error Handling

**Q34: How does this project handle API errors? What's missing?**
> Current: try/catch with `setError()` displaying error strings.
> Missing:
> - No **error boundaries** for render errors
> - No **retry logic** for network failures
> - No **toast notifications** (uses inline alerts only)
> - No **loading skeleton** (just "Loading..." text)
> - No **offline detection**

**Q35: What is an Error Boundary and where would you add one?**
> Class component with `componentDidCatch()` and `getDerivedStateFromError()`. Catches render errors in child tree. Add around `<EmployeesPage />` in `ProtectedRoute` to prevent full-app crash on render errors.

---

## ⚫ Level 4 — Expert (Architect / Lead)

### Architecture Decisions

**Q36: Critique the current frontend architecture. What would you change?**
> Issues:
> 1. **No state management** — auth logic scattered across components + localStorage
> 2. **No data fetching library** — manual `useEffect` + `useState` for every API call (no caching, deduplication, retry)
> 3. **No TypeScript** — no type safety on API responses or props
> 4. **No code splitting** — all pages loaded upfront
> 5. **No testing** — zero unit/integration/e2e tests
> 6. **Inline styles via CSS** — no CSS modules, styled-components, or Tailwind
>
> Improvements: React Query/TanStack Query, TypeScript, Zustand/Context, lazy loading, Vitest + Testing Library, error boundaries.

**Q37: How would you implement data fetching with React Query?**
> ```jsx
> const { data, isLoading, error } = useQuery({
>   queryKey: ['employees'],
>   queryFn: () => api.get('/employees').then(r => r.data),
> });
> const mutation = useMutation({
>   mutationFn: (emp) => api.post('/employees', emp),
>   onSuccess: () => queryClient.invalidateQueries(['employees']),
> });
> ```
> Benefits: automatic caching, background refetch, deduplication, retry, loading/error states, cache invalidation.

**Q38: How would you add code splitting/lazy loading?**
> ```jsx
> const EmployeesPage = lazy(() => import('./pages/EmployeesPage'));
> // In Routes:
> <Suspense fallback={<LoadingSpinner />}>
>   <Route path="/employees" element={<EmployeesPage />} />
> </Suspense>
> ```
> Reduces initial bundle size. Pages load on demand.

**Q39: How would you test this frontend?**
> | Level | Tool | What to test |
> |-------|------|-------------|
> | Unit | Vitest + Testing Library | Component rendering, form validation, state changes |
> | Integration | MSW (Mock Service Worker) | API interactions, login flow, CRUD operations |
> | E2E | Playwright/Cypress | Full user journeys: login → create → edit → delete |
> | Accessibility | axe-core | ARIA labels, keyboard navigation, color contrast |

**Q40: How would you handle real-time Kafka events on the frontend?**
> Backend doesn't push events to frontend currently. Options:
> 1. **WebSockets** — Spring WebSocket + SockJS/STOMP → consumer pushes events to connected clients
> 2. **Server-Sent Events (SSE)** — simpler unidirectional stream
> 3. **Polling** — `setInterval` to refetch (simplest but wasteful)
> 4. **GraphQL Subscriptions** — if migrating to GraphQL
>
> This would enable live table updates when another user creates/edits employees.

### Security

**Q41: How would you prevent XSS in this React app?**
> React auto-escapes JSX expressions (`{variable}`), preventing most XSS. Additional measures:
> - Never use `dangerouslySetInnerHTML`
> - Sanitize user input with DOMPurify if rendering HTML
> - Set `Content-Security-Policy` headers
> - Validate inputs on both client and server
> - Use HttpOnly cookies instead of localStorage for tokens

**Q42: The modal uses `e.stopPropagation()`. Why?**
> ```jsx
> <div className="modal-overlay" onClick={resetForm}>
>   <div className="modal" onClick={(e) => e.stopPropagation()}>
> ```
> Clicking the overlay closes the modal (calls `resetForm`). `stopPropagation()` prevents clicks inside the modal from bubbling up to the overlay, which would also close it.

---

## 🎯 Scenario-Based Questions

**S1: User logs in but gets redirected back to login immediately. Debug.**
> 1. Check if login API returns token: inspect Network tab → response body
> 2. Check `localStorage.getItem('token')` in console — is it stored?
> 3. Check `ProtectedRoute` — does it read the correct key?
> 4. Check response interceptor — is a 401 from another call clearing the token?
> 5. Check CORS — is the backend rejecting requests from `localhost:5173`?

**S2: Employee table shows stale data after creating a new employee.**
> 1. `handleSubmit` calls `fetchEmployees()` after create — is it awaited?
> 2. Is the API call succeeding? Check Network tab for `POST` response
> 3. Is `fetchEmployees()` being called before the POST completes? (missing `await`)
> 4. Is Redis cache on backend returning stale data? (cache eviction issue)

**S3: Form shows "[object Object]" as error message.**
> The backend returns a validation error object `{field: message}`. The current code handles this:
> ```jsx
> if (typeof msg === 'object') setError(Object.values(msg).join(', '));
> ```
> If this code path isn't reached, it falls through to `.toString()` which produces `[object Object]`. Debug the response shape.

**S4: User sees a blank white page. How do you debug?**
> 1. Open browser DevTools → Console tab for JavaScript errors
> 2. Check if `main.jsx` is loading (Network tab)
> 3. Check if `#root` element exists in `index.html`
> 4. Check for render errors — add an Error Boundary
> 5. Check Vite dev server is running (`npm run dev`)
> 6. Check build errors in terminal

---

## 💻 Code Walkthrough Questions

**C1: Why does `Navbar` parse localStorage JSON?**
> ```jsx
> const user = JSON.parse(localStorage.getItem('user') || '{}');
> ```
> `LoginPage` stores user data as JSON string. `|| '{}'` prevents `JSON.parse(null)` from throwing.

**C2: Why does the salary input use `parseFloat` before sending?**
> ```jsx
> const payload = { ...form, salary: parseFloat(form.salary) };
> ```
> HTML input values are always strings. Backend expects `Double salary`. Without parsing, the API rejects the request due to type mismatch.

**C3: What's the difference between `form.salary` and `emp.salary.toString()` in edit?**
> When editing, `handleEdit` converts number to string for the input field:
> ```jsx
> salary: emp.salary.toString()
> ```
> When submitting, `handleSubmit` converts back to number. HTML inputs only work with strings.

**C4: Why does `RegisterPage` use `setTimeout` for redirect?**
> ```jsx
> setSuccess('Account created! Redirecting...');
> setTimeout(() => navigate('/login'), 1500);
> ```
> Shows a success message for 1.5 seconds before navigating. Without the timeout, the user would never see the success message — redirect would happen instantly.

---

*End of Frontend Interview Guide*
