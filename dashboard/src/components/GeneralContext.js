import React, { useState, useEffect } from "react";
import axios from "axios";
import SellActionWindow from "./SellActionWindow";
import BuyActionWindow from "./BuyActionWindow";

const GeneralContext = React.createContext({
  currentUser: null,
  refreshUser: () => {},
  openBuyWindow: () => {},
  closeBuyWindow: () => {},
  openSellWindow: () => {},
  closeSellWindow: () => {},
});

export const GeneralContextProvider = (props) => {
  const [currentUser, setCurrentUser] = useState(null);
  const [isBuyWindowOpen, setIsBuyWindowOpen] = useState(false);
  const [isSellWindowOpen, setIsSellWindowOpen] = useState(false);
  const [selectedStockUID, setSelectedStockUID] = useState("");

  // ✅ SINGLE SOURCE OF TRUTH
  const refreshUser = () => {
    axios
      .get("http://localhost:8080/api/user/me", { withCredentials: true })
      .then((res) => {
        setCurrentUser(res.data);
        localStorage.setItem("userId", res.data.id);
      })
      .catch(() => {
        setCurrentUser(null);
        localStorage.removeItem("userId");
      });
  };

  // 🔑 LOAD USER ON APP START
  useEffect(() => {
    refreshUser();
  }, []);

  const openBuyWindow = (uid) => {
    setSelectedStockUID(uid);
    setIsBuyWindowOpen(true);
  };

  const openSellWindow = (uid) => {
    setSelectedStockUID(uid);
    setIsSellWindowOpen(true);
  };

  const closeBuyWindow = () => {
    setIsBuyWindowOpen(false);
    setSelectedStockUID("");
  };

  const closeSellWindow = () => {
    setIsSellWindowOpen(false);
    setSelectedStockUID("");
  };

  return (
    <GeneralContext.Provider
      value={{
        currentUser,
        refreshUser,
        openBuyWindow,
        openSellWindow,
        closeBuyWindow,
        closeSellWindow,
      }}
    >
      {props.children}
      {isBuyWindowOpen && <BuyActionWindow uid={selectedStockUID} />}
      {isSellWindowOpen && <SellActionWindow uid={selectedStockUID} />}
    </GeneralContext.Provider>
  );
};

export default GeneralContext;
