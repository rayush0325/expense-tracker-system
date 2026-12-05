import { useState } from "react";

export default function BudgetFormModal({ modalMode, handleSave, budgetData, handleClose, processing }) {

    const [formData, setFormData] = useState(() => getInitialFormData(budgetData));
    const [error, setError] = useState({});

    function getMonthName(monthNumber) {
        return new Date(2000, monthNumber - 1)
            .toLocaleString('en-US', { month: 'long' });
    }

    function getInitialFormData(budgetData) {
        return {
            categoryId: budgetData.categoryId,
            month: budgetData.month,
            year: budgetData.year,
            amount: budgetData.budgetAmount 
        }
    }

    function handleChange(e) {
        setFormData({
            ...formData,
            [e.target.name]: e.target.value
        });
        setError({
            ...error,
            [e.target.name]: ""
        });
    }

    function handleSubmit(e) {
        e.preventDefault();
        const validationError = validateForm();
        if (Object.keys(validationError).length > 0) {
            setError(validationError);
            return
        }
        if (modalMode === 'ADD') {
            handleSave(formData);
        }
        else if (modalMode === "UPDATE") {
            handleSave(formData, budgetData.budgetId);
        }
    }
    function validateForm() {
        const validationError = {};
        const amount = formData.amount;
        if (!amount) {
            validationError.amount = "amount cannot be empty"
        }
        else if (!(/^\d+(\.\d{1,2})?$/).test(amount)) {
            validationError.amount = "amount must have number only";
        }

        else if (Number(amount) <= 0) {
            validationError.amount = "amount must be positive";
        }
        return validationError;
    }
    return (
        <>
            <div className="modal-backdrop fade show"></div>
            <div className="modal d-block" id="staticBackdrop" data-bs-backdrop="static" data-bs-keyboard="false" tabindex="-1" aria-labelledby="staticBackdropLabel" aria-hidden="false">
                <div className="modal-dialog modal-dialog-centered">
                    <div className="modal-content">
                        <div className="modal-header">
                            <h1 className="modal-title fs-5" id="staticBackdropLabel">{modalMode === 'ADD' ? "ADD" : "EDIT"} Budget</h1>
                            <button type="button" className="btn-close" onClick={handleClose} disabled={processing}></button>
                        </div>
                        <div className="modal-body">
                            <form onSubmit={handleSubmit} className="d-flex flex-column">
                                <div className="mb-3">
                                    <label htmlFor="category" className="form-label">Category</label>
                                    <input disabled type="text" className="form-control" id="category"  value={`${budgetData.categoryName}`} />
                                </div>
                                <div className="mb-3">
                                    <label htmlFor="yearMonth" className="form-label">Month</label>
                                    <input  disabled type="text" className="form-control" id="yearMonth" value={`${getMonthName(formData.month)} ${formData.year}`} />
                                </div>
                                <div className="mb-3">
                                    <label htmlFor="amount" className="form-label">Amount</label>
                                    <input type="text" name="amount" value={formData.amount} className="form-control" onChange={handleChange} id="amount" placeholder="Enter amount" />
                                    {error.amount && <div className="text-danger">{error.amount}</div>}
                                </div>
                                <div className="d-flex gap-2 align-self-end">
                                    <button type="button" className="btn btn-secondary" onClick={handleClose} disabled={processing}>Close</button>
                                    <button type="submit " style={{width : "120px"}} className="btn btn-success" disabled={processing}>
                                        {(processing)
                                            ? (
                                                <div className="spinner-border spinner-border-sm" role="status">
                                                    <span className="visually-hidden">Loading...</span>
                                                </div>
                                            ) : "Save"
                                        }
                                    </button>
                                </div>
                            </form>
                        </div>

                    </div>
                </div>
            </div>
        </>
    )
}