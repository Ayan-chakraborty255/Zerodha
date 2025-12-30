import React, { useContext, useEffect } from "react";
import { Link } from "react-router-dom";
import GeneralContext from "./GeneralContext";

const Funds = () => {
  const { currentUser, refreshUser } = useContext(GeneralContext);

  // reload user when Funds page opens
  useEffect(() => {
    refreshUser && refreshUser();
  }, [refreshUser]);

  if (!currentUser) {
    return (
      <div className="funds">
        <p>Loading funds...</p>
      </div>
    );
  }

  const funds = currentUser.funds ?? 0;

  return (
    <>
      {/* TOP BAR (unchanged) */}
      <div className="funds">
        <p>Instant, zero-cost fund transfers with UPI</p>
        <Link className="btn btn-green">Add funds</Link>
        <Link className="btn btn-blue">Withdraw</Link>
      </div>

      {/* MAIN CONTENT (unchanged structure) */}
      <div className="row">
        <div className="col">
          <span>
            <p>Equity</p>
          </span>

          <div className="table">
            {/* ONLY REAL VALUE */}
            <div className="data">
              <p>Available balance</p>
              <p className="imp colored">{funds.toFixed(2)}</p>
            </div>

            {/* STATIC / PLACEHOLDER VALUES */}
            <div className="data">
              <p>Used margin</p>
              <p className="imp">0.00</p>
            </div>

            <div className="data">
              <p>Available cash</p>
              <p className="imp">{funds.toFixed(2)}</p>
            </div>

            <hr />

            <div className="data">
              <p>Opening Balance</p>
              <p>{funds.toFixed(2)}</p>
            </div>

            <div className="data">
              <p>Payin</p>
              <p>0.00</p>
            </div>

            <hr />

            <div className="data">
              <p>Total Collateral</p>
              <p>0.00</p>
            </div>
          </div>
        </div>

        {/* RIGHT COLUMN (unchanged) */}
        <div className="col">
          <div className="commodity">
            <p>You don't have a commodity account</p>
            <Link className="btn btn-blue">Open Account</Link>
          </div>
        </div>
      </div>
    </>
  );
};

export default Funds;
