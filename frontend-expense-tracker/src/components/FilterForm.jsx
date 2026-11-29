import { useState } from "react";

export default function FilterForm({ categoryList, filterExpenses }) {
    const [filterData, setFilterData] = useState({
        categoryId: "",
        from: "",
        to: ""
    })
    const isFilterCleared =
        !filterData.categoryId &&
        !filterData.from &&
        !filterData.to;

    const [errors, setErrors] = useState({});
    console.log(errors);
    function handleChange(e) {
        setFilterData({
            ...filterData,
            [e.target.name]: e.target.value
        })
        setErrors({
            ...errors,
            [e.target.name]: ""
        });
        setIsFilterCleared(false);
    }

    function handleSubmit(e) {
        e.preventDefault();

        const validationError = validateForm();
        if (Object.keys(validationError).length > 0) {
            setErrors(validationError);
            return
        }

        filterExpenses(filterData);
        setErrors({});

    }
    function handleClear() {
        if(isFilterCleared) return
        setFilterData({
            categoryId: "",
            from: "",
            to: ""
        });
        setErrors({});
        filterExpenses({
            categoryId: "",
            from: "",
            to: ""
        });
        // setIsFilterCleared(true)


    }

    function validateForm() {
        const validationError = {};


        const to = filterData.to;
        if (to && new Date(to) > new Date()) {
            validationError.to = "to cannot be in future";
        }

        const from = filterData.from;
        if (from && new Date(from) > new Date()) {
            validationError.from = "from cannot be in future";
        }

        else if (from && to && from > to) {
            validationError.from = "from cannot be greater than to";
        }

        return validationError;
    }
    return (

        <form className=" d-flex flex-column flex-md-row gap-5 justify-content-between align-items-center border border-white p-3 rounded h-25" onSubmit={handleSubmit} >
            <div className="row gap-2">
                <div className="col col-12 col-md-4">
                    <label className="form-label" htmlFor="category">Category</label>
                    <select className="form-select" onChange={handleChange} name="categoryId" value={filterData.categoryId}>
                        <option value={""}>Select category</option>
                        {categoryList.map((category) => {
                            return <option value={category.id}>{category.name}</option>
                        })}
                    </select>

                </div>
                <div className="col col-12 col-md-4">
                    <label className="form-label" htmlFor="from">From</label>
                    <input id="from" name="from" type="date" onChange={handleChange} value={filterData.from} className="form-control" />
                    {errors.from && <div className="text-danger">{errors.from}</div>}
                </div>
                <div className="col col-12 col-md-4">
                    <label className="form-label" htmlFor="to">To</label>
                    <input id="to" name="to" type="date" onChange={handleChange} value={filterData.to} className="form-control" />
                    {errors.to && <div className="text-danger">{errors.to}</div>}
                </div>
            </div>
            <div className="d-flex gap-3 align-self-end">
                <button type="submit" className="btn btn-primary  fs-5 px-5" >Filter</button>
                <button type="button" className="btn btn-outline-danger  fs-5 px-5" onClick={handleClear}>Clear</button>
            </div>


        </form>
    )
}