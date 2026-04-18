export function notFoundHandler(req, res) {
  res.status(404).json({ message: "Route not found." });
}

export function errorHandler(error, req, res, next) {
  console.error(error);

  const statusCode = error.statusCode || 500;
  const message = statusCode >= 500 ? "Something went wrong." : error.message;

  res.status(statusCode).json({ message });
}

