"use client";

import Image from "next/image";

export default function Home() {

    return (
        <main>

            {/* Background Image */}
            <div className="background">
                <Image
                    src="/Neon Circuit Grid Background.png"
                    alt="home-img"
                    fill
                    priority
                    style={{ objectFit: "cover" }}
                />
            </div>

            {/* Navbar */}
            <header>
                <nav>
                    <h2 className="Home-navbar">
                        FinDocAI Workspace
                    </h2>
                </nav>
            </header>

        </main>
    );
}