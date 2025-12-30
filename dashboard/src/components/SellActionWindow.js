import React, { useContext, useEffect, useState } from "react";
import axios from "axios";
import GeneralContext from "./GeneralContext";
import "./BuyActionWindow.css";

const SellActionWindow = ({ uid, closeSellWindow: closeProp }) => {
  const {
    closeSellWindow: closeFromContext,
    refreshUser,
  } = useContext(GeneralContext);

  const closeSellWindow = closeProp || closeFromContext || (() => {});

  const [maxSellQty, setMaxSellQty] = useState(0);
  const [stockQuantity, setStockQuantity] = useState(1);
  const [stockPrice, setStockPrice] = useState(0.0);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState(null);

  // fetch max sell quantity
  useEffect(() => {
    if (!uid) return;

    axios
      .get(`http://localhost:8080/api/holdings/quantity?name=${uid}`, {
        withCredentials: true,
      })
      .then((res) => setMaxSellQty(res.data))
      .catch(() => setMaxSellQty(0));
  }, [uid]);

  const handleSellClick = async () => {
    setError(null);
    setLoading(true);

    try {
      const me = await axios.get("http://localhost:8080/api/user/me", {
        withCredentials: true,
      });

      if (!me.data?.id) {
        throw new Error("Not logged in");
      }

      const payload = {
        name: uid,
        qty: Number(stockQuantity),
        price: Number(stockPrice),
        mode: "SELL",
        userId: Number(me.data.id),
      };

      const res = await axios.post(
        "http://localhost:8080/api/orders/newOrder",
        payload,
        { withCredentials: true }
      );

      console.log("Sell order placed:", res.data);

      // 🔥 IMPORTANT: refresh funds AFTER order processing
      setTimeout(() => {
        refreshUser();
      }, 6000);

      closeSellWindow();
    } catch (err) {
      console.error(err);
      setError("Failed to place sell order");
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="containerClass" id="Sell-window" draggable="true">
      <div className="regular-order">
        <h3>{uid}</h3>

        <div className="inputs">
          <fieldset>
            <legend>Qty.</legend>
            <input
              type="number"
              min="1"
              max={maxSellQty}
              value={stockQuantity}
              onChange={(e) => setStockQuantity(e.target.value)}
            />
          </fieldset>

          <fieldset>
            <legend>Price</legend>
            <input
              type="number"
              step="0.05"
              value={stockPrice}
              onChange={(e) => setStockPrice(e.target.value)}
            />
          </fieldset>
        </div>
      </div>

      <div className="buttons">
        <div>
          <button
            className="btn btn-blue"
            onClick={handleSellClick}
            disabled={loading}
          >
            {loading ? "Placing..." : "Sell"}
          </button>

          <button className="btn btn-grey" onClick={closeSellWindow}>
            Cancel
          </button>
        </div>
      </div>

      {error && <div style={{ color: "red", marginTop: 8 }}>{error}</div>}
    </div>
  );
};

export default SellActionWindow;
