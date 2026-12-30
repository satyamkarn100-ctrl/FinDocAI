"use client";
import Link from "next/link";
import { useState } from "react";
import { useRouter } from "next/navigation";
import axios from "axios";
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
  const router = useRouter();

  const [step, setStep] = useState("register"); // "register" ya "otp"
  const [form, setForm] = useState({
    fullName: "",
    email: "",
    password: "",
    confirm: "",
  });
  const [otp, setOtp] = useState("");
  const [showPass, setShowPass] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const onChange = (e) =>
    setForm((f) => ({ ...f, [e.target.name]: e.target.value }));

  const onSubmit = async (e) => {
    e.preventDefault();
    setError("");

    if (!form.fullName.trim() || !form.email.trim() || !form.password) {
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

    try {
      setLoading(true);
      await axios.post("http://localhost:8080/api/users/register", {
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
      });

      setStep("otp");
    } catch (err) {
      setError(
        err.response?.data?.message || "Failed to create account. Try again."
      );
    } finally {
      setLoading(false);
    }
  };

  const onVerifyOtp = async (e) => {
    e.preventDefault();
    setError("");

    if (otp.trim().length !== 6) {
      setError("Please enter the 6-digit verification code.");
      return;
    }

    try {
      setLoading(true);
      const res = await axios.post(
        "http://localhost:8080/api/users/register/verify-otp",
        {
          email: form.email.trim(),
          otp: otp.trim(),
        }
      );

      localStorage.setItem("token", res.data.token);
      router.push("/home");
    } catch (err) {
      setError(err.response?.data?.message || "Invalid or expired OTP.");
    } finally {
      setLoading(false);
    }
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
              <span className="reg-ficon">
                <Zap size={22} />
              </span>
              Fast & Accurate Invoice Processing
            </li>
            <li>
              <span className="reg-ficon">
                <BarChart3 size={22} />
              </span>
              Smart Analytics & Reports
            </li>
            <li>
              <span className="reg-ficon">
                <ShieldCheck size={22} />
              </span>
              Secure & Reliable
            </li>
          </ul>
        </section>

        <section className="reg-card">
          {step === "register" ? (
            <>
              <h2>Create Account</h2>
              <p className="reg-card-sub">
                Join FinDoc AI and start managing your invoices smarter.
              </p>

              <form onSubmit={onSubmit} className="reg-form">
                <label htmlFor="fullName">
                  Full Name <i>*</i>
                </label>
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

                <label htmlFor="email">
                  Email Address <i>*</i>
                </label>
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

                <label htmlFor="password">
                  Password <i>*</i>
                </label>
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

                <label htmlFor="confirm">
                  Confirm Password <i>*</i>
                </label>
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

                <button
                  type="submit"
                  className="reg-primary"
                  disabled={loading}
                >
                  <UserPlus size={18} />
                  {loading ? "Creating..." : "Create Account"}
                  <ArrowRight size={16} />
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
            </>
          ) : (
            <>
              <h2>Verify Your Email</h2>
              <p className="reg-card-sub">
                Enter the 6-digit code sent to <strong>{form.email}</strong>
              </p>

              <form onSubmit={onVerifyOtp} className="reg-form">
                <label htmlFor="otp">
                  Verification Code <i>*</i>
                </label>
                <div className="reg-field">
                  <ShieldCheck size={18} className="reg-icon" />
                  <input
                    id="otp"
                    name="otp"
                    type="text"
                    inputMode="numeric"
                    maxLength={6}
                    value={otp}
                    onChange={(e) => setOtp(e.target.value)}
                    placeholder="Enter 6-digit OTP"
                  />
                </div>

                {error && <p className="reg-error">{error}</p>}

                <button
                  type="submit"
                  className="reg-primary"
                  disabled={loading}
                >
                  {loading ? "Verifying..." : "Verify & Continue"}
                  <ArrowRight size={16} />
                </button>

                <button
                  type="button"
                  onClick={() => {
                    setStep("register");
                    setOtp("");
                    setError("");
                  }}
                  style={{
                    background: "none",
                    border: "none",
                    color: "#2563eb",
                    cursor: "pointer",
                    marginTop: "10px",
                    fontSize: "14px",
                  }}
                >
                  Wrong email? Go back
                </button>
              </form>
            </>
          )}
        </section>
      </main>
    </div>
  );
}
