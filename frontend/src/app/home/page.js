
"use client";

import { useState } from "react";
import {
    FileText,
    Plus,
    ChevronLeft,
    Menu,
    Settings
} from "lucide-react";

export default function Home() {

    const [sidebarOpen, setSidebarOpen] = useState(false);

    return (
        <main className="workspace">

            {/* Sidebar */}
            <aside className={`sidebar ${sidebarOpen ? "open" : ""}`}>

                {/* Sidebar Header */}
                <div className="sidebar-header">

                    <h3>FinDocAI</h3>

                    <button
                        type="button"
                        className="toggle-btn"
                        onClick={() => setSidebarOpen(false)}
                    >
                        <ChevronLeft size={20} />
                    </button>

                </div>

                {/* Sidebar Body */}
                <div className="sidebar-body">

                    <button className="new-invoice">
                        <Plus size={18} />
                        New Invoice
                    </button>

                    <p className="sidebar-heading">
                        INVOICE HISTORY
                    </p>

                    <div className="invoice-empty">
                        <FileText size={30} />

                        <p>No invoices yet</p>

                        <span>
                            Your uploaded invoices will appear here.
                        </span>
                    </div>

                </div>

                {/* Sidebar Footer */}
                <div className="sidebar-footer">
                    <Settings size={18} />
                    <span>Settings</span>
                </div>

            </aside>

            {/* Main Workspace */}
            <section className="main-content">

                <header className="navbar">

                    <button
                        className="menu-btn"
                        onClick={() => setSidebarOpen(true)}
                    >
                        <Menu size={22} />
                    </button>

                    <h2>FinDocAI Workspace</h2>

                </header>

                <div className="dashboard-content">
                    <h1>Welcome to FinDocAI</h1>
                    <p>Manage your invoices intelligently.</p>
                </div>

            </section>

        </main>
    );
}
