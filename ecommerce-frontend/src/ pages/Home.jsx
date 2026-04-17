import React, { useEffect, useState } from "react";
import { getProducts } from "../api/productApi";
import ProductCard from "../components/product/ProductCard";
import Navbar from "../components/layout/Navbar";

const Home = () => {
    const [products, setProducts] = useState([]);

    useEffect(() => {
        let isMounted = true;

        const fetchProducts = async () => {
            try {
                const res = await getProducts(0, 10);

                if (isMounted) {
                    setProducts(res.data); // ✅ correct (backend ApiResponse)
                }

            } catch (err) {
                console.error("Error fetching products", err);
            }
        };

        fetchProducts();

        return () => {
            isMounted = false;
        };
    }, []);

    return (
        <div className="bg-gray-100 min-h-screen">

            <Navbar />

            <div className="p-8">
                <h1 className="text-3xl font-bold mb-6">
                    Featured Products
                </h1>

                <div className="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6">
                    {products.map((product) => (
                        <ProductCard key={product.id} product={product} />
                    ))}
                </div>
            </div>

        </div>
    );
};

export default Home;