"use client";
import { useRouter } from "next/navigation";


export default function Home(){
    const router = useRouter();

    return (
        <div className="home-lgn">
            <h1>
                Welcome to FinDoc AI

            </h1>
        </div>
    );
}
