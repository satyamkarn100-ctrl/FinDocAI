"use client";

import { useState } from "react";
import Link from "next/link";

import {
  FileText,
  LogOut,
  PanelLeftOpen,
  PanelLeftClose,
} from "lucide-react";

export default function Home() {
  const [sidebarOpen, setSidebarOpen] = useState(false);
  const [invoiceHistory, setInvoiceHistory] = useState(false);

  function openSidebar() {
    setSidebarOpen(true);
  }

  function closeSidebar() {
    setSidebarOpen(false);
  }

  return (
    <>
      {/* Fixed Navbar + Fixed Left Sidebar Button */}
      <nav className="navbar-lgn">
        {!sidebarOpen && (
          <button className="sidebar-open-btn" onClick={openSidebar}>
            <PanelLeftOpen />
          </button>
        )}

        <Link href="/" className="logo">
          FinDoc AI Workspace
        </Link>
      </nav>

      {/* Fixed Sidebar (<main> ke bahar) */}
      <aside className={`sidebar ${sidebarOpen ? "open" : ""}`}>
        <div className="sidebar-header">
          <div>
            <h2>FinDoc AI</h2>
            <p className="sidebarpara">Invoice Intelligence</p>
          </div>

          <button onClick={closeSidebar}>
            <PanelLeftClose />
          </button>
        </div>

        <button onClick={() => setInvoiceHistory(!invoiceHistory)}>
          <FileText />
          Invoice History
        </button>

        {invoiceHistory && (
          <div>
            <p>No invoices yet.</p>
          </div>
        )}

        <button>
          <LogOut />
          Logout
        </button>
      </aside>

      {/* Scrollable Workspace Content */}
      <main className="home-main">
        <div className="home-layout">
          <div className="left-cards">
            <div className="dashboard-cards">
              <div className="card">
                <h3>Drop Invoice PDF or image here or <br />
                  <input type="file"
                          accept=".png,.pdf,.jpg,.jpeg"
                          />

                </h3>
              </div>
            </div>

            <div className="extract-inv-card">
              <div className="card2">
                <h4>Extracted Invoice</h4>
              </div>
            </div>
          </div>

          <div className="ask-ai-card">
            <div className="card3">
              <h4>Ask AI Copilot</h4>
            </div>
          </div>
        </div>
      </main>
    </>
  );
}
