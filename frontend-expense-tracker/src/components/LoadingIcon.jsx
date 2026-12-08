export default function LoadingIcon() {
    return (
        <div className="d-flex flex-column align-items-center gap-3">
            <div className="spinner-border" role="status"></div>
            <div role="status" className="fs-5">Loading...</div>
        </div>
    )
}