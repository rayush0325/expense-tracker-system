import { useEffect, useState } from "react"
import apiClient from "../services/apiClient";
import { handleApiError } from "../utils/handleApiError";
import ExpenseForm from "../components/ExpenseForm";
import ConfirmDeleteModal from "../components/ConfirmDeleteModal";
import DesktopExpenseList from "../components/DesktopExpenseList/DesktopExpenseList";
import MobileExpenseList from "../components/MobileExpenseList";
import LoadingErrorMessage from "../components/LoadingErrorMessage";
import FilterForm from "../components/FilterForm";
import { toast } from "react-toastify";
import BudgetWarningToast from "../components/BudgetWarningToast";

export default function ExpenseManagementPage() {
    const [pageData, setPageData] = useState({
        content: [],
        page: {
            totalPages: 0
        }
    });
    const expenseList = pageData.content;

    const [categoryList, setCategoryList] = useState([]);
    const [formMode, setFormMode] = useState(null);
    const [selectedExpense, setSelectedExpense] = useState(null);
    const [processing, setProcessing] = useState(false);
    const [loadingExpenses, setLoadingExpenses] = useState(true);
    const [loadingCategories, setLoadingCategories] = useState(false);
    const [isLoadingError, setIsLoadingError] = useState(false);
    const [selectedPageNumber, setSelectedPageNumber] = useState(0);
    const [sortBy, setSortBy] = useState("");
    const [filterData, setFilterData] = useState({
        categoryId: "",
        from: "",
        to: ""
    })
    const totalPages = pageData.page.totalPages;

    const pageNumbers = [];
    for (let pageNo = 0; pageNo < totalPages; pageNo++) {
        pageNumbers.push(pageNo);
    }

    useEffect(() => {
        getcategoryList();
    }, []);
    useEffect(() => {
        getPageData();
    }, [selectedPageNumber, filterData, sortBy]);



    async function getPageData() {
        const queryParams = new URLSearchParams();

        queryParams.set("page", selectedPageNumber);
        Object.entries(filterData).forEach(([key, value]) => {
            if (value) {
                queryParams.set(key, value)
            }
        })

        if (sortBy) { queryParams.set("sort", sortBy) }

        const queryString = queryParams.toString();

        setLoadingExpenses(true);
        setIsLoadingError(false);
        try {
            const response = await apiClient.get(`/expenses/?${queryString}`);
            setPageData(response.data);
        } catch (error) {
            setIsLoadingError(true);
            handleApiError(error);
        } finally {
            setLoadingExpenses(false);
        }
    }

    async function getcategoryList() {
        setLoadingCategories(true);
        try {
            const response = await apiClient.get("/categories/");
            setCategoryList(response.data);
        } catch (error) {
            handleApiError(error);
        } finally {
            setLoadingCategories(false);
        }

    }

    async function addExpense(formData) {
        setProcessing(true);
        try {
            const response = await apiClient.post("/expenses/", formData);
            checkBudgetWarning(response.data);
            closeForm()
            await getPageData();
        } catch (error) {
            handleApiError(error);
        } finally {
            setSelectedPageNumber(0)
            setProcessing(false);
        }

    }
    async function updateExpense(formData, expenseId) {
        setProcessing(true);
        try {
            const response = await apiClient.put(`/expenses/${expenseId}`, formData);
            checkBudgetWarning(response.data)
            closeForm()
            await getPageData();
        } catch (error) {
            handleApiError(error);
        } finally {
            setProcessing(false);
        }
    }
    async function deleteExpense(expenseId) {
        try {
            setProcessing(true);
            await apiClient.delete(`/expenses/${expenseId}`);
            closeForm()
            await getPageData();
        } catch (error) {
            handleApiError(error);
        } finally {
            setSelectedPageNumber(0);
            setProcessing(false);
        }
    }
    function handleExpenseAddition() {
        setFormMode('ADD')
    }
    function handleExpenseUpdate(expense) {
        setSelectedExpense(expense)
        setFormMode('UPDATE')

    }
    function handleExpenseDelete(expense) {
        setSelectedExpense(expense)
        setFormMode('DELETE')
    }

    function closeForm() {
        setSelectedExpense(null);
        setFormMode(null)
    }

    function filterExpenses(filterData) {
        setFilterData(filterData);
        setSelectedPageNumber(0);
    }

    function checkBudgetWarning(expenseResponse) {
        if (expenseResponse.budgetWarning) {
            toast.warning(
                <BudgetWarningToast warning={expenseResponse.budgetWarning} />,
                {
                    icon : false,
                    autoClose: 6000,
                    closeOnClick: false
                }
            )
        }
    }

    return (
        <div className="min-vh-100 bg-dark text-white p-3 " >
            <div className="d-flex gap-3 flex-column flex-md-row justify-content-between  mb-3">
                <h1 className="mb-3">Expense Management</h1>
                {!formMode && <button className="btn btn-primary border border-info  fs-5 align-self-end align-self-md-center " aria-controls="example-collapse-text" aria-expanded={`${formMode !== null}`} onClick={handleExpenseAddition}>+ Add Expense</button>}
            </div>
            <div className={`collapse ${formMode ? "show" : ""} `} id="example-collapse-text" >
                {formMode === 'ADD' && <ExpenseForm key={'ADD'} handleSaveExpense={addExpense} mode={formMode} handleClose={closeForm} processing={processing} categoryList={categoryList} loadingCategories={loadingCategories} />}
                {formMode === 'UPDATE' && <ExpenseForm key={selectedExpense.id} handleSaveExpense={updateExpense} expense={selectedExpense} mode={formMode} handleClose={closeForm} processing={processing} categoryList={categoryList} loadingCategories={loadingCategories} />}
                {formMode === 'DELETE' && <ConfirmDeleteModal id={selectedExpense.id} handleCancel={closeForm} handleConfirmDelete={deleteExpense} deleting={processing} />}
            </div>
            <hr />
            <FilterForm categoryList={categoryList} filterExpenses={filterExpenses} />
            <hr />
            <div className="">
                {loadingExpenses ? (
                    <h3>Loading expenses...</h3>
                ) : (isLoadingError) ? (
                    <LoadingErrorMessage onRetry={getPageData} resourceName={"expenses"} />
                ) : (expenseList.length === 0) ? (
                    <div className="text-center py-5">
                        <h4>No expenses yet</h4>
                        <p className="text-secondary">
                            Start tracking your expenses by adding one.
                        </p>
                    </div>
                ) : (
                    <>
                        <div className="row mb-3 justify-content-between">
                            <h3 className="col col-6 col-4">Your Expenses</h3>
                            <div className="col col-6 col-md-4 ">
                                <select className="form-select  bg-dark text-white" onChange={(e) => setSortBy(e.target.value)} value={sortBy} aria-label="Default select example">
                                    <option value="">Sort By</option>
                                    <option value="expenseDate,asc">Date : old first</option>
                                    <option value="expenseDate,desc">Date : new first</option>
                                    <option value="amount,asc">amount : lowest first</option>
                                    <option value="amount,desc">amount :highest first</option>
                                </select>
                            </div>
                        </div>

                        <div className="d-none d-md-block">
                            <DesktopExpenseList expenseList={expenseList} handleExpenseUpdate={handleExpenseUpdate} handleExpenseDelete={handleExpenseDelete} />
                        </div>
                        <div className="d-block d-md-none">
                            <MobileExpenseList expenseList={expenseList} handleExpenseUpdate={handleExpenseUpdate} handleExpenseDelete={handleExpenseDelete} />
                        </div>
                    </>
                )
                }

            </div>
            <hr />
            <nav className="">
                <ul className="pagination justify-content-center">
                    {totalPages > 5 && (
                        <li className={`page-item ${(selectedPageNumber === 0) ? "disabled" : ""}`}  >
                            <button className="page-link" onClick={() => { if (selectedPageNumber > 0) { setSelectedPageNumber(selectedPageNumber - 1) } }}>
                                Previous
                            </button>
                        </li>
                    )}
                    {pageNumbers.map((pageNumber) => {

                        return (
                            <li key={pageNumber} className={`page-item ${pageNumber === selectedPageNumber ? "active" : ""}`} >
                                <button onClick={(e) => { setSelectedPageNumber(pageNumber) }} className="page-link">
                                    {pageNumber}
                                </button>
                            </li>
                        )
                    })}
                    {totalPages > 5 && (
                        <li className={`page-item ${(selectedPageNumber === totalPages - 1) ? "disabled" : ""}`}  >
                            <button className="page-link" onClick={() => { if (selectedPageNumber < totalPages - 1) { setSelectedPageNumber(selectedPageNumber + 1) } }}>
                                Next
                            </button>
                        </li>
                    )}
                </ul>
            </nav>
        </div>
    )
}