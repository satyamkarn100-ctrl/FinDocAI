
"use client";

import { useState } from "react";
import {
    FileText,
    Plus,
    ChevronLeft,
    Menu,
    Settings,
    PanelLeftOpen,
    PanelLeftClose
} from "lucide-react";

export default function Home() {

    const [sidebarOpen, setSidebarOpen] = useState(false);

    function openSidebar(){
        setSidebarOpen(true);
    }
    function closeSidebar(){
        setSidebarOpen(false);
    }

    return (

        <main>
            <button onClick={openSidebar}>
                <PanelLeftOpen />
            </button>

            <aside className={`sidebar ${sidebarOpen ? "open": ""}`}>
                sidebar
            </aside>

            <aside className={`sidebar ${sidebarOpen ? "open" : ""}`}>
                <button onClick={closeSidebar}>
                    <PanelLeftClose />                    
                </button>
            </aside>

        </main>
    );
}
