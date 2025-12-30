import React, { useEffect, useState } from "react";
import axios from "axios";
import { watchlist } from "../data/data";


const marketMap = {};
watchlist.forEach((s) => {
  marketMap[s.name] = s;
});

const Holdings = () => {
  const [allHoldings, setAllHoldings] = useState([]);
  const [loading, setLoading] = useState(true);

  useEffect(() => {
    axios
      .get("http://localhost:8080/api/holdings/allHoldings", {
        withCredentials: true,
      })
      .then((res) => {
        setAllHoldings(res.data.holdings);
      })
      .catch((err) => {
        console.error("Error fetching holdings", err);
      })
      .finally(() => {
        setLoading(false);
      });
  }, []);

  if (loading) {
    return (
      <h4 style={{ textAlign: "center", marginTop: "50px" }}>
        Loading...
      </h4>
    );
  }


  let totalInvestment = 0;
  let totalCurrentValue = 0;

  allHoldings.forEach((stock) => {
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
      <h3 className="title">Holdings ({allHoldings.length})</h3>

      <div className="order-table">
        <table>
          <thead>
            <tr>
              <th>Instrument</th>
              <th>Qty.</th>
              <th>Avg. cost</th>
              <th>LTP</th>
              <th>Cur. val</th>
              <th>P&L</th>
              <th>Net chg.</th>
              <th>Day chg.</th>
            </tr>
          </thead>

          <tbody>
            {allHoldings.map((stock, index) => {
              const market = marketMap[stock.name];

              const ltp = market ? market.price : 0;
              const currval = ltp * stock.qty;
              const investment = stock.avg * stock.qty;
              const profit = currval - investment;

              const profitPercent =
                stock.avg > 0
                  ? ((ltp - stock.avg) / stock.avg) * 100
                  : 0;

              const profitClass = profit >= 0 ? "profit" : "loss";

              const dayChange = market ? market.percent : "-";
              const dayClass = market
                ? market.isDown
                  ? "loss"
                  : "profit"
                : "";

              return (
                <tr key={index}>
                  <td>{stock.name}</td>
                  <td>{stock.qty}</td>
                  <td>{stock.avg.toFixed(2)}</td>
                  <td>{ltp.toFixed(2)}</td>
                  <td>{currval.toFixed(2)}</td>
                  <td className={profitClass}>
                    {profit.toFixed(2)}
                  </td>
                  <td className={profitClass}>
                    {profitPercent.toFixed(2)}%
                  </td>
                  <td className={dayClass}>{dayChange}</td>
                </tr>
              );
            })}
          </tbody>
        </table>
      </div>

  
      <div className="row totals-row">
        <div className="col total-box">
          <h4 className="value">
            ₹ {totalInvestment.toFixed(2)}
          </h4>
          <p className="label">Total investment</p>
        </div>

        <div className="col total-box">
          <h4 className="value">
            ₹ {totalCurrentValue.toFixed(2)}
          </h4>
          <p className="label">Current value</p>
        </div>

        <div className="col total-box">
          <h4
            className={`value ${
              totalProfit >= 0 ? "profit" : "loss"
            }`}
          >
            ₹ {totalProfit.toFixed(2)} (
            {totalProfitPercent.toFixed(2)}%)
          </h4>
          <p className="label">P&amp;L</p>
        </div>
      </div>
    </>
  );
};

export default Holdings;
