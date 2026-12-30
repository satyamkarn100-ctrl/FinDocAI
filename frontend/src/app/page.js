"use client";

import {useState} from "react";
import { useRouter } from "next/navigation";
import axios from "axios";
import Image from "next/image";
import Link from "next/link";

export default function LoginPage() {
    const router = useRouter();
    const [email,setEmail] = useState("");
    const [password,setPassword] = useState("");
    const [errorMsg, setErrorMsg] = useState("");

    // // Password rules
    // const hasMinLength = password.length >= 8;
    // const hasUppercase = /[A-Z]/.test(password);
    // const hasLowercase = /[a-z]/.test(password);
    // const hasNumber  = /\d/.test(password);
    // const hasSpecialCharacter =
    // /[!@#$%^&*]/.test(password);

    async function handleSubmit(event) {

        event.preventDefault();
        setErrorMsg("");

        try {
          const res = await axios.post("http://localhost:8080/api/users/login",{
            email,password,
          });

          localStorage.setItem("user",JSON.stringify(res.data));

          router.push("/home");
        } catch(err){
          setErrorMsg(
            err.response?.data?.message || "Invalid email or password"
          );
        }

  }
  return (
    <main className="login-page">
      <nav className="navbar">
        <Link href="/" className="logo">
          <svg width="42" height="42" viewBox="0 0 24 24" fill="none">
            <path
              d="M6 2h8l6 6v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z"
              fill="#2563eb"
            />
            <rect x="8" y="9" width="5" height="2" rx="1" fill="white" />
            <rect x="8" y="13" width="8" height="2" rx="1" fill="white" />
            <rect x="8" y="17" width="8" height="2" rx="1" fill="white" />
          </svg>

          <span>
            FinDoc <b>AI</b>
          </span>
        </Link>

        <div className="nav-right">
          <Link href="/about">About</Link>
          <span className="line" />
          <Link href="/register" className="create-account-nav">
            Create account
          </Link>
        </div>
      </nav>

      <section className="login-card">
        <Image
          src="/Modern Fintech Analytics Illustration.png"
          alt=""
          fill
          priority
          className="card-background"
        />

        <div className="login-content">
          <div className="card-logo">
            <svg width="40" height="40" viewBox="0 0 24 24" fill="none">
              <path
                d="M6 2h8l6 6v12a2 2 0 0 1-2 2H6a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2z"
                fill="#2563eb"
              />
              <rect x="8" y="9" width="5" height="2" rx="1" fill="white" />
              <rect x="8" y="13" width="8" height="2" rx="1" fill="white" />
              <rect x="8" y="17" width="8" height="2" rx="1" fill="white" />
            </svg>

            <span>
              FinDoc <b>AI</b>
            </span>
          </div>

          <h1>Welcome back</h1>

          <p className="subtitle">
            Sign in to manage your invoices and insights.
          </p>

          <form className="login-form" onSubmit={handleSubmit}>
            <label htmlFor="email">Email address</label>

            <input
              id="email"
              name="email"
              type="email"
              placeholder="you@example.com"
              value={email}
              onChange={(event)=> setEmail(event.target.value)}
              required
            />
            <div className="password-label">
              <label htmlFor="password">Password</label>  </div>


            <input
              id="password"
              name="password"
              type="password"
              placeholder="Enter your password"
              value={password}
              onChange={(event)=> setPassword(event.target.value)}
              required

            />



              <Link href="/forgot-password" className="forget-password-link">
                Forgot password?
              </Link>

              {errorMsg && (
                <p style={{ color: "#dc2626", fontSize: "14px", margin: "4px 0" }}>
                  {errorMsg}
                </p>
              )}

            <button type="submit" className="sign-in-form-button">
              Sign In
            </button>
          </form>

          <div className="or-divider">
            <span />
            OR
            <span />
          </div>

          <button type="button" className="google-button">
            <span className="google-icon">G</span>
            Continue with Google
          </button>

          <p className="register-text">
            Don&apos;t have an account?{" "}
            <Link href="/register">Create account</Link>
          </p>
        </div>
      </section>
    </main>
  );
}
