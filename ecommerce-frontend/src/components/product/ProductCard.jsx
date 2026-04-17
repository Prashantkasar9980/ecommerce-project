import React from "react";

const ProductCard = ({ product }) => {
    return (
        <div className="bg-white rounded-2xl shadow-lg hover:shadow-2xl transition p-4">

            <img
                src={product.imageUrls?.[0]}
                alt={product.name}
                className="h-48 w-full object-cover rounded-xl"
            />

            <div className="mt-3">
                <h2 className="text-lg font-semibold">{product.name}</h2>

                <p className="text-gray-500 text-sm line-clamp-2">
                    {product.description}
                </p>

                <div className="flex justify-between items-center mt-3">
          <span className="text-xl font-bold text-green-600">
            ₹{product.price}
          </span>

                    <button className="bg-black text-white px-4 py-2 rounded-lg hover:bg-gray-800">
                        Add
                    </button>
                </div>
            </div>
        </div>
    );
};

export default ProductCard;