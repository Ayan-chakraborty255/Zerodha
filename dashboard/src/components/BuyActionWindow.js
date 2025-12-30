// BuyActionWindow.jsx
import React, { useContext, useState } from "react";
import axios from "axios";
import GeneralContext from "./GeneralContext";
import "./BuyActionWindow.css";

const BuyActionWindow = ({ uid, closeBuyWindow: closeProp }) => {
  const ctx = useContext(GeneralContext || {});
  const closeFromContext = ctx && ctx.closeBuyWindow ? ctx.closeBuyWindow : null;

  
  const closeBuyWindow = closeProp || closeFromContext || (() => {});

  const [stockQuantity, setStockQuantity] = useState(1);
  const [stockPrice, setStockPrice] = useState(0.0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  const COMMON_MARGIN_PERCENT = 0.2;
  const totalOrderValue =
    Number(stockQuantity || 0) * Number(stockPrice || 0);
  const marginRequired =
    totalOrderValue * COMMON_MARGIN_PERCENT;

  const getCurrentUser = async () => {
    try {
      const res = await axios.get("http://localhost:8080/api/user/me", {
        withCredentials: true,
      });
      return res.data;
    } catch (e) {
      return null;
    }
  };
  
  const handleBuyClick = async () => {
    setError(null);
    setLoading(true);

    const me = await getCurrentUser();
    if (!me || !me.id) {
      setError("You must be logged in. Please login and try again.");
      setLoading(false);
      return;
    }

    const payload = {
      name: uid,
      qty: Number(stockQuantity),
      price: Number(stockPrice),
      mode: "BUY",
      userId: Number(me.id),
    };

    try {
      const res = await axios.post(
        "http://localhost:8080/api/orders/newOrder",
        payload,
        { withCredentials: true }
      );
      console.log("Order created:", res.data);
      closeBuyWindow();
    } catch (err) {
      console.error("Order error:", err.response || err);
      if (err.response && err.response.status === 403) {
        setError("Request blocked (403). Check server CORS/CSRF settings.");
      } else if (err.response && err.response.status === 401) {
        setError("Unauthorized — login expired.");
      } else {
        setError("Failed to create order. See console for details.");
      }
    } finally {
      setLoading(false);
    }
  };

  const handleCancelClick = () => {
    setError(null);
    closeBuyWindow();
  };

  return (
    <div className="containerClass" id="buy-window" draggable="true">
      <div className="regular-order">
        <h3>{uid}</h3>
        <div className="inputs">
          <fieldset>
            <legend>Qty.</legend>
            <input
              type="number"
              min="1"
              onChange={(e) => setStockQuantity(e.target.value)}
              value={stockQuantity}
            />
          </fieldset>
          <fieldset>
            <legend>Price</legend>
            <input
              type="number"
              step="0.05"
              onChange={(e) => setStockPrice(e.target.value)}
              value={stockPrice}
            />
          </fieldset>
        </div>
      </div>

      <div className="buttons">
        <span>Margin required ₹{marginRequired.toFixed(2)}</span>
        <div>
          <button
            className="btn btn-blue"
            onClick={handleBuyClick}
            disabled={loading}
          >
            {loading ? "Placing..." : "Buy"}
          </button>
          <button className="btn btn-grey" onClick={handleCancelClick}>
            Cancel
          </button>
        </div>
      </div>

      {error && <div style={{ color: "red", marginTop: 8 }}>{error}</div>}
    </div>
  );
};

export default BuyActionWindow;
