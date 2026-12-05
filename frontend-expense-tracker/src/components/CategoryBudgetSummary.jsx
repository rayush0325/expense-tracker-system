export default function CategoryBudgetSumary({ summary, handleAddBudget, handleUpdateBudget, handleDeleteBudget }) {

    const budgetDetails = {
        budgetId: summary.budgetId,
        categoryId: summary.categoryId,
        categoryName: summary.categoryName,
        budgetAmount: summary.budgetAmount
    }
    const hasBudget = summary.budgetAmount != null;
    console.log(hasBudget);
    return (
        <div className="text-white border border-white rounded-4 p-4 mb-3">
            <div className="d-flex justify-content-between align-items-center mb-3">
                <div className="fs-5 fw-medium">{summary.categoryName}</div>
                {(hasBudget)
                    ? (
                        <div className="d-flex gap-2 align-items-center">
                            {summary.overBudget && <div className="text-danger border border-danger rounded-pill px-2">Over budget</div>}
                            <div className="dropdown">
                                <button className="btn btn-dark " type="button" data-bs-toggle="dropdown" aria-expanded="false">
                                    <i className="bi bi-three-dots-vertical"></i>
                                </button>
                                <ul className="dropdown-menu bg-dark border border-white" >
                                    <li><button className="dropdown-item text-success" onClick={() => handleUpdateBudget(budgetDetails)} href="/"><i className="bi bi-pencil me-2"></i>Edit</button></li>
                                    <li><button className="dropdown-item text-danger" onClick={() => handleDeleteBudget(budgetDetails)}><i className="bi bi-trash me-2"></i>Delete</button></li>
                                </ul>
                            </div>
                        </div>
                    ) : (
                        <div className="border border-white rounded-pill px-2">No budget</div>
                    )
                }

            </div>
            <div className="d-flex justify-content-between mb-3">
                <div>Spent: ₹{summary.spentAmount}</div>
                <div>{(hasBudget) ? `of   ₹${summary.budgetAmount}` : "Budget: —"}</div>
            </div>
            {(hasBudget) &&
                <div className="progress mb-3" role="progressbar" >
                    <div className={`progress-bar  ${(summary.overBudget) ? "bg-danger" : "bg-success"}`} style={{ width: `${summary.percentUsed}%` }}> </div>
                </div>
            }
            <div className="d-flex justify-content-between">
                <div>{(hasBudget) ? `${summary.percentUsed}%  used` : ""}</div>
                {(hasBudget)
                    ? <div>
                        ₹{Math.abs(summary.remaining)}
                        {summary.overBudget ? " over" : " remaining"}
                    </div>
                    : <button className="btn btn-outline-primary " onClick={() => handleAddBudget(budgetDetails)}>+ Set Budget</button>
                }
            </div>
        </div>
    )
}