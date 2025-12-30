import React, {
  useEffect,
  useState,
  useContext,
  useCallback,
  useRef,
} from "react";
import axios from "axios";

import GeneralContext from "./GeneralContext";
import "./Orders.css";

const Orders = () => {
  const { currentUser } = useContext(GeneralContext || {});
  const [orders, setOrders] = useState([]);
  const [loading, setLoading] = useState(false);
  const { refreshUser } = useContext(GeneralContext);
  // keeps track of which orders are already scheduled for processing
  const processedOrdersRef = useRef(new Set());

  const getUserId = () => {
    if (currentUser && currentUser.id) return currentUser.id;
    const x = localStorage.getItem("userId");
    return x ? Number(x) : null;
  };

  const fetchOrders = useCallback(async () => {
    const id = getUserId();
    if (!id) {
      setOrders([]);
      return;
    }

    setLoading(true);
    try {
      const res = await axios.get(
        `http://localhost:8080/api/orders/user/${id}`,
        { withCredentials: true }
      );
      setOrders(res.data || []);
    } catch (err) {
      console.error("Failed to fetch orders", err);
      setOrders([]);
    } finally {
      setLoading(false);
    }
  }, [currentUser]);

  useEffect(() => {
    fetchOrders();
  }, [fetchOrders]);

  const processOrderWithDelay = (orderId) => {
    setTimeout(async () => {
      try {
        await axios.post(
          `http://localhost:8080/api/orders/process/${orderId}`,
          {},
          { withCredentials: true }
        );

        fetchOrders(); // refresh orders
        refreshUser(); // 🔥 refresh funds
      } catch (err) {
        console.error("Failed to process order", err);
      }
    }, 5000);
  };

  // IMPORTANT: ensure each PENDING order is processed ONLY ONCE
  useEffect(() => {
    orders.forEach((o) => {
      if (o.status === "PENDING" && !processedOrdersRef.current.has(o.id)) {
        processedOrdersRef.current.add(o.id);
        processOrderWithDelay(o.id);
      }
    });
  }, [orders]);

  if (loading) {
    return (
      <div className="orders">
        <p>Loading...</p>
      </div>
    );
  }

  if (!orders.length) {
    return (
      <div className="orders">
        <p>You haven't placed any orders yet</p>
      </div>
    );
  }

  return (
    <div className="orders">
      <h2>Your Orders</h2>
      <table>
        <thead>
          <tr>
            <th>Name</th>
            <th>Qty</th>
            <th>Price</th>
            <th>Mode</th>
            <th>Status</th>
          </tr>
        </thead>
        <tbody>
          {orders.map((o) => (
            <tr key={o.id}>
              <td>{o.name}</td>
              <td>{o.qty}</td>
              <td>{o.price}</td>
              <td>{o.mode}</td>
              <td className={`status ${o.status?.toLowerCase()}`}>
                {o.status}
              </td>
            </tr>
          ))}
        </tbody>
      </table>
    </div>
  );
};

export default Orders;
