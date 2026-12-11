import React from "react";
import { BrowserRouter as Router, Routes, Route, Navigate } from "react-router-dom";
import TAView from "./calendar/TAView";
import StudentView from "./calendar/StudentView";
import GuestView from "./pages/guestView";
import FavoritesPage from "./calendar/FavoritesPage";
import { getCookie, logout } from "./services/api";

function App() {
  const loginEmail = getCookie();

  return (
    <Router basename="/finalproject">
      <div>
        {/* Signed-in bar with log out */}
        {loginEmail && (
          <nav style={{ padding: "10px", backgroundColor: "#84a9ac", display: "flex", justifyContent: "flex-end", alignItems: "center", color: "white" }}>
            {loginEmail}
            <button
              onClick={logout}
              style={{ marginLeft: "12px", padding: "4px 12px", border: "1px solid white", borderRadius: "4px", background: "transparent", color: "white", cursor: "pointer" }}
            >
              Log out
            </button>
          </nav>
        )}
        {/* Routes */}
        <Routes>
          <Route path="/" element={<Navigate to="/guest" />} /> {/* Auto redirect */}
          <Route path="/ta" element={<TAView />} />
          <Route path="/student" element={<StudentView />} />
          <Route path="/guest" element={<GuestView />} />
          <Route path="/favorites" element={<FavoritesPage />} />
        </Routes>
      </div>
    </Router>
  );
}

export default App;