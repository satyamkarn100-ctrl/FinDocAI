"use client";
import Link from "next/link";
import { useState } from "react";
import {
  Eye,
  EyeOff,
  User,
  Mail,
  LockKeyhole,
  UserPlus,
  ArrowRight,
  Zap,
  BarChart3,
  ShieldCheck,
} from "lucide-react";

export default function RegisterPage() {
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    confirm: "",
  });
  const [showPass, setShowPass] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [error, setError] = useState("");

  const onChange = (e) =>
    setForm((f) => ({ ...f, [e.target.name]: e.target.value }));

  const onSubmit = (e) => {
    e.preventDefault();
    setError("");

    if (!form.fullName || !form.email || !form.password) {
      setError("Please fill all required fields.");
      return;
    }
    if (form.password.length < 8) {
      setError("Password must be at least 8 characters.");
      return;
    }
    if (form.password !== form.confirm) {
      setError("Passwords do not match.");
      return;
    }

    // TODO: yaha apna register API call lagana
    console.log("register:", form.fullName, form.email);
  };

  return (
    <div className="reg-page">
      <nav className="reg-nav">
        <Link href="/" className="reg-logo">
          <svg width="28" height="27" viewBox="0 0 24 24" fill="none">
            <path
              d="M6 2h8l6 6v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z"
              fill="#2563eb"
            />
            <rect x="8" y="9" width="5" height="2" rx="1" fill="#fff" />
            <rect x="8" y="13" width="8" height="2" rx="1" fill="#fff" />
            <rect x="8" y="17" width="8" height="2" rx="1" fill="#fff" />
          </svg>
          FinDoc <span className="reg-ai">AI</span>
        </Link>

        <div className="reg-nav-right">
          <span>Already have an account?</span>
          <Link href="/" className="reg-signin-btn">
            Sign In <ArrowRight size={16} />
          </Link>
        </div>
      </nav>

      <main className="reg-layout">
        <section className="reg-hero">
          <h1>
            Create Your Account
            <br />
            with <span className="reg-ai">FinDoc AI</span>
          </h1>
          <p className="reg-sub">
            Upload invoices, extract data with AI, and get smart insights — all
            in one place.
          </p>

          <ul className="reg-features">
            <li>
              <span className="reg-ficon"><Zap size={22} /></span>
              Fast &amp; Accurate Invoice Processing
            </li>
            <li>
              <span className="reg-ficon"><BarChart3 size={22} /></span>
              Smart Analytics &amp; Reports
            </li>
            <li>
              <span className="reg-ficon"><ShieldCheck size={22} /></span>
              Secure &amp; Reliable
            </li>
          </ul>
        </section>

        <section className="reg-card">
          <h2>Create Account</h2>
          <p className="reg-card-sub">
            Join FinDoc AI and start managing your invoices smarter.
          </p>

          <form onSubmit={onSubmit} className="reg-form">
            <label htmlFor="fullName">Full Name <i>*</i></label>
            <div className="reg-field">
              <User size={18} className="reg-icon" />
              <input
                id="fullName"
                name="fullName"
                value={form.fullName}
                onChange={onChange}
                placeholder="Enter your full name"
              />
            </div>

            <label htmlFor="email">Email Address <i>*</i></label>
            <div className="reg-field">
              <Mail size={18} className="reg-icon" />
              <input
                id="email"
                name="email"
                type="email"
                value={form.email}
                onChange={onChange}
                placeholder="Enter your email address"
              />
            </div>

            <label htmlFor="password">Password <i>*</i></label>
            <div className="reg-field">
              <LockKeyhole size={18} className="reg-icon" />
              <input
                id="password"
                name="password"
                type={showPass ? "text" : "password"}
                value={form.password}
                onChange={onChange}
                placeholder="Create a strong password"
              />
              <button
                type="button"
                className="reg-eye"
                onClick={() => setShowPass((s) => !s)}
                aria-label="Toggle password"
              >
                {showPass ? <Eye size={18} /> : <EyeOff size={18} />}
              </button>
            </div>

            <label htmlFor="confirm">Confirm Password <i>*</i></label>
            <div className="reg-field">
              <LockKeyhole size={18} className="reg-icon" />
              <input
                id="confirm"
                name="confirm"
                type={showConfirm ? "text" : "password"}
                value={form.confirm}
                onChange={onChange}
                placeholder="Confirm your password"
              />
              <button
                type="button"
                className="reg-eye"
                onClick={() => setShowConfirm((s) => !s)}
                aria-label="Toggle confirm password"
              >
                {showConfirm ? <Eye size={18} /> : <EyeOff size={18} />}
              </button>
            </div>

            {error && <p className="reg-error">{error}</p>}

            <button type="submit" className="reg-primary">
              <UserPlus size={18} /> Create Account <ArrowRight size={16} />
            </button>
          </form>

          <div className="reg-divider">
            <span /> or continue with <span />
          </div>

          <button type="button" className="reg-google">
            <b>G</b> Sign up with Google
          </button>

          <p className="reg-terms">
            By creating an account, you agree to our{" "}
            <Link href="/terms">Terms of Service</Link> and{" "}
            <Link href="/privacy">Privacy Policy</Link>.
          </p>
        </section>
      </main>
    </div>
  );
}
