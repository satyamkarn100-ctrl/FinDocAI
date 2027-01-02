
"use client";

import { useState } from "react";
import Link from "next/link";

import {
    FileText,
    LogOut,
    PanelLeftOpen,
    PanelLeftClose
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
            {/* Navbar */}
            <nav className="navbar-lgn">
                <Link href="/" className="logo">
                    FinDoc AI Workspace
                </Link>
            </nav>

            <main>

                {/* Open Sidebar Button */}
                {!sidebarOpen && (
                    <button onClick={openSidebar}>
                        <PanelLeftOpen />
                    </button>
                )}

                {/* Sidebar */}
                <aside className={`sidebar ${sidebarOpen ? "open" : ""}`}>

                    {/* Sidebar Header */}
                    <div className="sidebar-header">

                        <div>
                            <h2>FinDoc AI</h2>
                            <p className="sidebarpara">
                                Invoice Intelligence
                            </p>
                        </div>

                        <button onClick={closeSidebar}>
                            <PanelLeftClose />
                        </button>

                    </div>

                    {/* Invoice History */}
                    <button
                        onClick={() => setInvoiceHistory(!invoiceHistory)}
                    >
                        <FileText />
                        Invoice History
                    </button>

                    {invoiceHistory && (
                        <div>
                            <p>No invoices yet.</p>
                        </div>
                    )}

                    {/* Logout */}
                    <button>
                        <LogOut />
                        Logout
                    </button>

                </aside>

                <div className="home-layout">
    <div className="left-cards">
        <div className="dashboard-cards">
            <div className="card">
                <h3>Drop Invoice PDF or image here or browse file</h3>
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
