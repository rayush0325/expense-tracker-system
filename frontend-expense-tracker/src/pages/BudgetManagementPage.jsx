import { useEffect, useState } from "react";
import CategoryBudgetSumary from "../components/CategoryBudgetSummary";
import apiClient from "../services/apiClient";
import { handleApiError } from "../utils/handleApiError";
import BudgetFormModal from "../components/BudgetFormModal";
import ConfirmDeleteModal from "../components/ConfirmDeleteModal";
import LoadingErrorMessage from "../components/LoadingErrorMessage";

export default function BudgetManagementPage() {
  
    const [modalMode, setModalMode] = useState(null);
    const [pageData, setPageData] = useState({
        content: [],
        page: {
            totalPages: 0
        }
    });

    const [processing, setProcessing] = useState(false);
    const [loadingBudgets, setLoadingBudgets] = useState(false);
    const [isLoadingError, setIsLoadingError] = useState(false);

    const [yearMonth, setYearMonth] = useState({
        monthNumber: new Date().getMonth() + 1,
        year: new Date().getFullYear()
    });

    const [selectedBudget, setSelectedBudget] = useState(null);

    const categoryBudgetSummaryList = pageData.content;

    const monthName = new Date(2000, yearMonth.monthNumber - 1)
        .toLocaleString('en-US', { month: 'long' });

    useEffect(() => {
        getPageData();
    }, [yearMonth]);

    async function getPageData() {
        setLoadingBudgets(true);
        setIsLoadingError(false);
        const queryParams = new URLSearchParams();
        queryParams.set("month", yearMonth.monthNumber);
        queryParams.set("year", yearMonth.year);
        const queryString = queryParams.toString();

        try {
            const response = await apiClient.get(`/budgets/status/?${queryString}`);
            setPageData(response.data)
        } catch (error) {
            setIsLoadingError(true);
            handleApiError(error);
        } finally {
            setLoadingBudgets(false);
        }
    }

    function setPrevMonth() {
        let prevMonthNum = yearMonth.monthNumber - 1;
        let year = yearMonth.year;

        if (prevMonthNum === 0) {
            prevMonthNum = 12;
            year = year - 1;
        }
        setYearMonth({
            monthNumber: prevMonthNum,
            year: year
        });
    }
    function setNextMonth() {
        let nextMonthNum = yearMonth.monthNumber + 1;
        let year = yearMonth.year;

        if (nextMonthNum === 13) {
            nextMonthNum = 1;
            year = year + 1;
        }
        setYearMonth({
            monthNumber: nextMonthNum,
            year: year
        });

    }

    function handleAddBudget(budgetData) {
        setModalMode("ADD");
        setSelectedBudget({
            ...budgetData,
            month: yearMonth.monthNumber,
            year: yearMonth.year
        });

    }
    function handleUpdateBudget(budgetData) {

        setModalMode("UPDATE");
        setSelectedBudget({
            ...budgetData,
            month: yearMonth.monthNumber,
            year: yearMonth.year,
        });

    }
    function handleDeleteBudget(budgetData) {
        setModalMode("DELETE");
        setSelectedBudget(budgetData)
    }
    async function addBudget(budgetData) {
        setProcessing(true);

        try {
            await apiClient.post("/budgets/", budgetData);
            closeForm();
            await getPageData();
        } catch (error) {
            handleApiError(error)
        } finally {
            setProcessing(false);
        }
    }
    async function updateBudget(budgetData, budgetId) {
        setProcessing(true);
        try {
            await apiClient.put(`/budgets/${budgetId}`, budgetData);
            closeForm();
            await getPageData();
        } catch (error) {
            handleApiError(error)
        } finally {
            setProcessing(false);
        }
    }
    async function deleteBudget(budgetId) {
        setProcessing(true);
        try {
            await apiClient.delete(`/budgets/${budgetId}`);
            closeForm();
            await getPageData();
        } catch (error) {
            handleApiError(error)
        } finally {
            setProcessing(false);
        }
    }
    function closeForm() {
        setModalMode(null);
        setSelectedBudget(null);
    }
    return (
        <div className="min-vh-100 p-3 bg-dark text-white">

            {modalMode === "ADD" && <BudgetFormModal processing={processing} budgetData={selectedBudget} modalMode={"ADD"} handleSave={addBudget} handleClose={closeForm} />}
            {modalMode === "UPDATE" && <BudgetFormModal processing={processing} budgetData={selectedBudget} modalMode={"UPDATE"} handleSave={updateBudget} handleClose={closeForm} />}
            {modalMode === "DELETE" && <ConfirmDeleteModal id={selectedBudget.budgetId} handleConfirmDelete={deleteBudget} deleting={processing} handleCancel={closeForm} />}
            <div className="d-flex justify-content-between align-items-center">
                <div>
                    <h1>Budgets</h1>
                    <h5>Track your monthly spending by category</h5>
                </div>
                <div className="fs-5">{monthName} {yearMonth.year}</div>
            </div>
            <hr />
            <div>
                <div className="d-flex justify-content-between align-items-center mb-4 ">
                    <div className="fs-4 ">Select Month</div>
                    <div className="d-flex gap-2">
                        <button className="btn btn-outline-secondary" onClick={setPrevMonth}>prev</button>
                        <input className="form-control text-center"  disabled value={`${monthName} ${yearMonth.year}`} />
                        <button className="btn btn-outline-secondary" onClick={setNextMonth}>next</button>
                    </div>
                </div>
                {loadingBudgets
                    ? (<div className="d-flex flex-column align-items-center gap-3">
                        <div className="spinner-border" role="status"></div>
                        <div role="status" className="fs-5">Loading...</div>
                    </div>
                    ) : (isLoadingError
                            ? (
                                <LoadingErrorMessage resourceName={"budgets"} onRetry={getPageData}/>
                            ): (
                            <>
                            <div>
                            <div className=" d-flex justify-content-between align-items-center mb-3 h-100">
                                <h4>Category budgets</h4>
                                <div className="fs-5">{categoryBudgetSummaryList.length} categories</div>
                            </div>
                            {categoryBudgetSummaryList.map((summary) => {
                                return <CategoryBudgetSumary key={summary.categoryId} summary={summary} handleAddBudget={handleAddBudget} handleUpdateBudget={handleUpdateBudget} handleDeleteBudget={handleDeleteBudget} />
                            })}
                        </div>
                            </>
                        )
                        
                        
                    )
                }


            </div>
        </div>
    )
}