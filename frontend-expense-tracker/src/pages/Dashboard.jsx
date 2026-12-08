import { useEffect, useState } from "react";
import { Bar, BarChart, CartesianGrid, Cell, Legend, Pie, PieChart, ResponsiveContainer, Tooltip, XAxis, YAxis } from "recharts";
import apiClient from "../services/apiClient";
import { handleApiError } from "../utils/handleApiError";
import LoadingIcon from "../components/LoadingIcon";
import LoadingErrorMessage from "../components/LoadingErrorMessage";

export default function Dashboard() {

    const [monthlyExpenseReport, setMonthlyExpenseReport] = useState({
        monthlyExpenseSums: [],
        periodTotal: 0
    })

    const [categoryExpenseSumReport, setCategoryExpenseSumReport] = useState({
        categoryExpenseSums: [],
        expenseTotal: 0
    })

    const [monthRange, setMonthRange] = useState(() => getMonthRange(6));
    const [categorydateRange, setCategoryDateRange] = useState(() => getCurrentMonthDateRange());

    const monthlyExpenseSums = monthlyExpenseReport?.monthlyExpenseSums
        .map((entry) => {
            return {
                ...entry,
                monthName: getMonthName(entry.month - 1).substring(0, 3)
            }
        });

    const categoryExpenseSums = categoryExpenseSumReport.categoryExpenseSums;

    const currentMonthSummary = monthlyExpenseSums.at(-1);

    const totalExpenseThisMonth = currentMonthSummary?.expenseSum ?? 0;
    const totalTransactions = currentMonthSummary?.expenseCount ?? 0;

    const [monthlyExpenseLoading, setMonthlyExpenseLoading] = useState(false);
    const [monthlyExpenseLoadingError, setMonthlyExpenseLoadingError] = useState(false);
    const [categoryReportLoading, setCategoryReportLoading] = useState(false);
    const [categoryReportLoadingError, setCategoryReportLoadingError] = useState(false);

    const [error, setError] = useState(null);

    useEffect(() => {
        if (monthRange) {
            getMonthlyExpenseReport();
        }
    }, [monthRange]);

    useEffect(() => {
        if (categorydateRange.startDate > categorydateRange.endDate) {
            console.log("start date is after end date")
            setError("start date is after end date");
            return;
        }
        setError(null);
        getCategoryExpenseSumReport();
    }, [categorydateRange]);

    async function getMonthlyExpenseReport() {
        setMonthlyExpenseLoading(true);
        setMonthlyExpenseLoadingError(false);
        const queryParams = new URLSearchParams();

        if (monthRange) {
            queryParams.set("startDate", monthRange.startDate);
            queryParams.set("endDate", monthRange.endDate);
        }

        const queryString = queryParams.toString();
        try {
            const response = await apiClient.get(`/report/monthly?${queryString}`);
            setMonthlyExpenseReport(response.data);
        } catch (error) {
            setMonthlyExpenseLoadingError(true);
            handleApiError(error);
        } finally {
            setMonthlyExpenseLoading(false);
        }
    }
    async function getCategoryExpenseSumReport() {
        setCategoryReportLoadingError(false);
        setCategoryReportLoading(true);
        const queryParams = new URLSearchParams();
        if (categorydateRange) {
            queryParams.set("startDate", categorydateRange.startDate);
            queryParams.set("endDate", categorydateRange.endDate);
        }

        const queryString = queryParams.toString();
        try {
            const response = await apiClient.get(`/report/category/?${queryString}`);
            setCategoryExpenseSumReport(response.data);
        } catch (error) {
            setCategoryReportLoadingError(true);
            handleApiError(error);
        } finally {
            setCategoryReportLoading(false);
        }
    }

    function getFormattedDate(date) {
        return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`;
    }

    function getCurrentMonthDateRange() {
        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth();
        return {
            startDate: getFormattedDate(new Date(year, month, 1)),
            endDate: getFormattedDate(today)
        }
    }


    function getMonthRange(months) {
        const today = new Date();
        const year = today.getFullYear();
        const month = today.getMonth();

        const endDate = new Date(year, month + 1, 0);

        const lastNMonths = months;

        const startDate = new Date(year, month - lastNMonths + 1, 1);

        return {
            startDate: getFormattedDate(startDate),
            endDate: getFormattedDate(endDate)
        }
    }

    function getMonthName(month) {
        const year = new Date().getFullYear();
        const monthName = new Date(year, month).toLocaleString('default', { month: 'long' });
        return monthName

    }

    function handleMonthRangeChange(e) {
        setMonthRange(getMonthRange(e.target.value));

    }

    function handleChange(e) {

        setCategoryDateRange({
            ...categorydateRange,
            [e.target.name]: e.target.value
        });
    }

    const generateColors = (count) => {
        return Array.from({ length: count }, (_, index) => {
            const hue = (index * 360) / count;
            return `hsl(${hue}, 60%, 40%)`;
        });
    };

    const COLORS = generateColors(categoryExpenseSums.length);


    return (
        <div className="min-vh-100 bg-dark text-white p-3">
            <div className="mb-3 d-flex justify-content-between align-items-center">
                <h1>Dashboard</h1>
                <div className="fs-5 text-success">{getMonthName(new Date().getMonth())} {new Date().getFullYear()}</div>
            </div>
            <hr />
            <div className="mb-3 p-3 row" >
                <div className="col-6  d-flex flex-column align-items-center">
                    <div>
                        <div>Total Expenses</div>
                        <div className="fw-medium fs-4">₹ {totalExpenseThisMonth}</div>
                        <div>This Month</div>
                    </div>
                </div>
                <div className="col-6 d-flex flex-column align-items-center">
                    <div>
                        <div>Total Transactions</div>
                        <div className="fw-medium fs-4">{totalTransactions}</div>
                        <div>This Month</div>
                    </div>

                </div>
            </div>
            <div className="d-flex flex-column align-items-center">
                <div className="border border-white p-4 mb-5 h-25 rounded-5 w-75">
                    <h4 className="mb-4">Monthly Expenses</h4>
                    <div className="mb-5 w-25">
                        <div className="dropdown ">
                            <select className="form-select" onChange={handleMonthRangeChange} aria-label="Default select example">
                                <option selected value={6}>Last 6 months</option>
                                <option value={12}>Last 12 months</option>
                            </select>
                        </div>
                    </div>
                    <div >
                        {monthlyExpenseLoading
                            ? (<LoadingIcon />
                            ) : (
                                (monthlyExpenseLoadingError)
                                    ? <LoadingErrorMessage resourceName={"monthly expenses"} onRetry={getMonthlyExpenseSummary} />
                                    : <div>
                                        {monthlyExpenseReport.periodTotal === 0
                                            ? <div className="fs-5 text-center">No expenses for given period</div>
                                            : (
                                                <ResponsiveContainer width="100%" height={300} >
                                                    <BarChart data={monthlyExpenseSums}>
                                                        <XAxis dataKey="monthName" width={"100%"} />
                                                        <YAxis />
                                                        <Tooltip />
                                                        <Legend />
                                                        <Bar dataKey={"expenseSum"} fill="#2e54c7" width="100%" />
                                                    </BarChart>
                                                </ResponsiveContainer>
                                           )
                                        } 

                                    </div>
                            )
                        }
                    </div>

                </div>
                <div className="border border-white p-4 mb-3 rounded-5  w-75">
                    <h4 className="mb-4">Spending by Category</h4>
                    <div className="row ">
                        <form className="col col-12 col-md-3 d-flex flex-column justify-content-center">
                            <div className="mb-3 ">
                                <label htmlFor="startDate" className="form-label">Start Date</label>
                                <input type="date" name="startDate" onChange={handleChange} value={categorydateRange.startDate} className="form-control " id="startDate" placeholder="name@example.com" />
                            </div>
                            <div className=" mb-3 ">
                                <label htmlFor="endDate" className="form-label">End Date</label>
                                <input type="date" name="endDate" onChange={handleChange} value={categorydateRange.endDate} className="form-control" id="endDate" placeholder="name@example.com" />
                            </div>
                            {error && <div>{error}</div>}
                        </form>

                        <div className="col col-12 col-md-9 ">
                            <div className="">
                            {categoryReportLoading
                                ? (<LoadingIcon />
                                ) : (
                                    (categoryReportLoadingError)
                                        ? <LoadingErrorMessage resourceName={"category report"} onRetry={getCategoryExpenseSumReport} />
                                        : <div>
                                            {categoryExpenseSumReport.expenseTotal === 0
                                                ? <div className="fs-5 text-center">No expenses for given period</div>
                                                : (<div>
                                                    <ResponsiveContainer width="100%" height={300}>
                                                        <PieChart>
                                                            <Pie
                                                                data={categoryExpenseSums}
                                                                dataKey="expenseSum"
                                                                nameKey="categoryName"
                                                                cx="50%"
                                                                cy="50%"
                                                                outerRadius={100}
                                                                fill="#FF8042"
                                                                label
                                                            >
                                                                <Tooltip />
                                                                <Legend />
                                                                {categoryExpenseSums.map((entry, index) => (
                                                                    <Cell
                                                                        key={entry.categoryId}
                                                                        fill={COLORS[index % COLORS.length]}
                                                                    />
                                                                ))}
                                                            </Pie>

                                                        </PieChart>
                                                    </ResponsiveContainer>
                                                    </div>
                                                )}

                                        </div>
                                )
                            }
                            </div>
                        </div>

                    </div>
                </div>
            </div>
        </div>
    )
}