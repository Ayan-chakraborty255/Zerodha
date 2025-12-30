import React, { useEffect, useState, useContext } from "react";
import axios from "axios";
import GeneralContext from "./GeneralContext";
import { watchlist } from "../data/data";
import "./Summary.css";

// map watchlist for quick lookup
const marketMap = {};
watchlist.forEach((s) => {
  marketMap[s.name] = s;
});

const Summary = () => {
  const { currentUser, refreshUser } = useContext(GeneralContext);
  const [holdings, setHoldings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    if (!currentUser?.id) return;

    refreshUser();

    axios
      .get("http://localhost:8080/api/holdings/allHoldings", {
        withCredentials: true,
      })
      .then((res) => {
        setHoldings(res.data.holdings || []);
      })
      .catch(() => {
        setHoldings([]);
      })
      .finally(() => setLoading(false));
  }, [currentUser?.id]);

  if (!currentUser || loading) {
    return <p>Loading summary...</p>;
  }

  // 🔢 SAME CALCULATION AS HOLDINGS
  let totalInvestment = 0;
  let totalCurrentValue = 0;

  holdings.forEach((stock) => {
    const market = marketMap[stock.name];
    const ltp = market ? market.price : 0;

    totalInvestment += stock.avg * stock.qty;
    totalCurrentValue += ltp * stock.qty;
  });

  const totalProfit = totalCurrentValue - totalInvestment;
  const totalProfitPercent =
    totalInvestment > 0
      ? (totalProfit / totalInvestment) * 100
      : 0;

  return (
    <>
      {/* USER */}
      <div className="username">
        <h6>Hi, {currentUser.username || currentUser.email}!</h6>
        <hr className="divider" />
      </div>

      {/* FUNDS */}
      <div className="section">
  <span>
    <p>Equity</p>
  </span>

  <div className="equity-card">
    <h2 className="equity-amount">
      ₹ {currentUser.funds.toFixed(2)}
    </h2>
    <p className="equity-label">Available balance</p>
  </div>

  <hr className="divider" />
</div>


      {/* HOLDINGS SUMMARY */}
      <div className="section">
        <span>
          <p>Holdings ({holdings.length})</p>
        </span>

        <div className="data">
          <div className="first">
            <h3 className={totalProfit >= 0 ? "profit" : "loss"}>
              {totalProfit.toFixed(2)}{" "}
              <small>{totalProfitPercent.toFixed(2)}%</small>
            </h3>
            <p>P&amp;L</p>
          </div>

          <hr />

          <div className="second">
            <p>
              Current Value <span>{totalCurrentValue.toFixed(2)}</span>
            </p>
            <p>
              Investment <span>{totalInvestment.toFixed(2)}</span>
            </p>
          </div>
        </div>

        <hr className="divider" />
      </div>
    </>
  );
};

export default Summary;
