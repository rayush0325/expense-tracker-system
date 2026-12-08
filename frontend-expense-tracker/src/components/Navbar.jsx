import { useContext } from "react";
import { Link, NavLink } from "react-router-dom";
import { AuthContext } from "../context/AuthContext";
import { UserContext } from "../context/UserContext";
export function Navbar() {
    const { loggedIn, logout } = useContext(AuthContext);

    function handleLogout() {
        logout();
    }
    const { user } = useContext(UserContext);
    return (
        <nav className="navbar navbar-expand-lg bg-dark-subtle ">
            <div className="container-fluid">
                <Link className="navbar-brand" to="/">Expense Tracker</Link>
                <button
                    className="navbar-toggler"
                    type="button"
                    data-bs-toggle="collapse"
                    data-bs-target="#navbarContent"
                    aria-controls="navbarContent"
                    aria-expanded="false"
                    aria-label="Toggle navigation"
                >
                    <span className="navbar-toggler-icon"></span>
                </button>

                <div className="collapse navbar-collapse   " id="navbarContent">
                    <div className="navbar-nav ms-auto align-items-start">
                        <NavLink className="nav-link" to="/">Home</NavLink>
                        {!loggedIn && (
                            <>
                                <NavLink className="nav-link" to="/register">Register</NavLink>
                                <NavLink className="nav-link" to="/login">Login</NavLink>

                            </>
                        )
                        }
                        {loggedIn && (
                            <>
                                {user.role === 'ADMIN' && (
                                    <NavLink className="nav-link" to="/admin">Admin-Dashboard</NavLink>
                                )}
                                <NavLink className="nav-link" to="/dashboard" >Dashboard</NavLink>
                                <NavLink className="nav-link" to="/expenses" >Expenses</NavLink>
                                <NavLink className="nav-link" to="/categories" >Categories</NavLink>
                                <NavLink className="nav-link" to="/budgets" >Budgets</NavLink>
                                <NavLink className="nav-link " to="/profile">Profile({user.name})</NavLink>
                                <button type="button " onClick={handleLogout} className="btn btn-danger ">Logout</button>
                            </>
                        )}
                    </div>

                </div>
            </div>
        </nav>
    )
}