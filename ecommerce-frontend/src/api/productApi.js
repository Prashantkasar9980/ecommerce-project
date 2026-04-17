import API from "./axios";

export const getProducts = async (page = 0, size = 10) => {
    const res = await API.get(`/users/products?page=${page}&size=${size}`);
    return res.data;
};