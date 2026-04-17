import React from "react";
import { Link } from "react-router-dom";

const Navbar = () => {
    return (
        <div className="flex justify-between items-center px-8 py-4 bg-black text-white">

            <h1 className="text-2xl font-bold">Ecommerce AI</h1>

            <div className="flex gap-6">
                <Link to="/">Home</Link>
                <Link to="/cart">Cart</Link>
                <Link to="/login">Login</Link>
            </div>
        </div>
    );
};

export default Navbar;