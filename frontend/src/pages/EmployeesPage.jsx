import { useState, useEffect } from 'react';
import api from '../api/axios';

export default function EmployeesPage() {
  const [employees, setEmployees] = useState([]);
  const [showForm, setShowForm] = useState(false);
  const [editing, setEditing] = useState(null);
  const [form, setForm] = useState({ name: '', email: '', department: '', salary: '' });
  const [error, setError] = useState('');
  const [loading, setLoading] = useState(true);

  const fetchEmployees = async () => {
    try {
      const res = await api.get('/employees');
      setEmployees(res.data);
    } catch (err) {
      setError('Failed to load employees');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    fetchEmployees();
  }, []);

  const resetForm = () => {
    setForm({ name: '', email: '', department: '', salary: '' });
    setEditing(null);
    setShowForm(false);
    setError('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    const payload = { ...form, salary: parseFloat(form.salary) };

    try {
      if (editing) {
        await api.put(`/employees/${editing}`, payload);
      } else {
        await api.post('/employees', payload);
      }
      resetForm();
      fetchEmployees();
    } catch (err) {
      const msg = err.response?.data;
      if (typeof msg === 'object') {
        setError(Object.values(msg).join(', '));
      } else {
        setError(msg?.message || 'Operation failed');
      }
    }
  };

  const handleEdit = (emp) => {
    setForm({
      name: emp.name,
      email: emp.email,
      department: emp.department,
      salary: emp.salary.toString(),
    });
    setEditing(emp.id);
    setShowForm(true);
  };

  const handleDelete = async (id) => {
    if (!window.confirm('Are you sure you want to delete this employee?')) return;
    try {
      await api.delete(`/employees/${id}`);
      fetchEmployees();
    } catch {
      setError('Failed to delete employee');
    }
  };

  if (loading) {
    return <div className="page-container"><div className="loader">Loading...</div></div>;
  }

  return (
    <div className="page-container">
      <div className="page-header">
        <div>
          <h1>Employees</h1>
          <p className="subtitle">{employees.length} total employees</p>
        </div>
        <button
          className="btn btn-primary"
          onClick={() => { resetForm(); setShowForm(true); }}
        >
          + Add Employee
        </button>
      </div>

      {error && <div className="alert alert-error">{error}</div>}

      {/* Modal Form */}
      {showForm && (
        <div className="modal-overlay" onClick={resetForm}>
          <div className="modal" onClick={(e) => e.stopPropagation()}>
            <div className="modal-header">
              <h2>{editing ? 'Edit Employee' : 'Add Employee'}</h2>
              <button className="btn-close" onClick={resetForm}>✕</button>
            </div>
            <form onSubmit={handleSubmit}>
              <div className="form-group">
                <label htmlFor="emp-name">Full Name</label>
                <input
                  id="emp-name"
                  type="text"
                  value={form.name}
                  onChange={(e) => setForm({ ...form, name: e.target.value })}
                  placeholder="John Doe"
                  required
                />
              </div>
              <div className="form-group">
                <label htmlFor="emp-email">Email</label>
                <input
                  id="emp-email"
                  type="email"
                  value={form.email}
                  onChange={(e) => setForm({ ...form, email: e.target.value })}
                  placeholder="john@company.com"
                  required
                />
              </div>
              <div className="form-row">
                <div className="form-group">
                  <label htmlFor="emp-dept">Department</label>
                  <input
                    id="emp-dept"
                    type="text"
                    value={form.department}
                    onChange={(e) => setForm({ ...form, department: e.target.value })}
                    placeholder="Engineering"
                    required
                  />
                </div>
                <div className="form-group">
                  <label htmlFor="emp-salary">Salary ($)</label>
                  <input
                    id="emp-salary"
                    type="number"
                    value={form.salary}
                    onChange={(e) => setForm({ ...form, salary: e.target.value })}
                    placeholder="85000"
                    required
                    min="0"
                    step="0.01"
                  />
                </div>
              </div>
              <div className="form-actions">
                <button type="button" className="btn btn-secondary" onClick={resetForm}>
                  Cancel
                </button>
                <button type="submit" className="btn btn-primary">
                  {editing ? 'Update' : 'Create'}
                </button>
              </div>
            </form>
          </div>
        </div>
      )}

      {/* Employee Table */}
      {employees.length === 0 ? (
        <div className="empty-state">
          <div className="empty-icon">📋</div>
          <h3>No employees yet</h3>
          <p>Add your first employee to get started</p>
        </div>
      ) : (
        <div className="table-container">
          <table>
            <thead>
              <tr>
                <th>ID</th>
                <th>Name</th>
                <th>Email</th>
                <th>Department</th>
                <th>Salary</th>
                <th>Actions</th>
              </tr>
            </thead>
            <tbody>
              {employees.map((emp) => (
                <tr key={emp.id}>
                  <td className="td-id">#{emp.id}</td>
                  <td className="td-name">{emp.name}</td>
                  <td className="td-email">{emp.email}</td>
                  <td>
                    <span className="badge">{emp.department}</span>
                  </td>
                  <td className="td-salary">
                    ${emp.salary.toLocaleString()}
                  </td>
                  <td className="td-actions">
                    <button
                      className="btn btn-sm btn-edit"
                      onClick={() => handleEdit(emp)}
                    >
                      Edit
                    </button>
                    <button
                      className="btn btn-sm btn-delete"
                      onClick={() => handleDelete(emp.id)}
                    >
                      Delete
                    </button>
                  </td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      )}
    </div>
  );
}
