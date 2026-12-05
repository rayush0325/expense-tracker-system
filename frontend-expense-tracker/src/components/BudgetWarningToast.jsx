export default function BudgetWarningToast({ warning }) {
    return (
        <div>
            <div className="d-flex align-items-center gap-2">
                <i className="bi bi-exclamation-triangle-fill text-warning"></i>
                <strong>Budget limit exceeded</strong>
            </div>
            <div>Your expense was saved successfully.</div>
            <hr />
            <div>
                <table className="table justify-content-between">
                    <tr>
                        <td>Category</td>
                        <td className="fw-bold">{warning.categoryName}</td>
                    </tr>
                    <tr>
                        <td>Budget</td>
                        <td>₹ {warning.budgetAmount}</td>
                    </tr>
                    <tr>
                        <td>Total spent</td>
                        <td>₹ {warning.spentAmount}</td>
                    </tr>
                    <tr>
                        <td>Over by</td>
                        <td className="text-danger">₹ {warning.overBy}</td>
                    </tr>
                </table>
            </div>
        </div>
    )
}