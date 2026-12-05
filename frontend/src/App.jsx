
import { useState } from "react";
import "./App.css";

function App() {
  const [code, setCode] = useState("");
  const [language, setLanguage] = useState("Java");
  const [review, setReview] = useState(null);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  const handleReview = async () => {
    if (!code.trim()) {
      setError("Please enter code to review.");
      return;
    }

    setLoading(true);
    setError("");
    setReview(null);

    try {
      const response = await fetch(
        `${import.meta.env.VITE_API_BASE_URL || ""}/api/review`,
        {
          method: "POST",
          headers: {
            "Content-Type": "application/json",
          },
          body: JSON.stringify({ code, language }),
        }
      );

      const responseText = await response.text();

      let data;

      try {
        data = JSON.parse(responseText);
      } catch {
        throw new Error(
          `Server returned an invalid response: ${responseText.slice(0, 200)}`
        );
      }

      if (!response.ok) {
        throw new Error(data.message || "Review failed.");
      }

      const reviewData = JSON.parse(data.review);
      setReview(reviewData);

    } catch (err) {
      setError(err.message || "Unable to connect to the server.");
    } finally {
      setLoading(false);
    }
  };

  const handleClear = () => {
    setCode("");
    setReview(null);
    setError("");
  };

  return (
    <main className="container">
      <header>
        <h1>AI Code Review Assistant</h1>
        <p>
          Find bugs, security issues, and improve your code with AI.
        </p>
      </header>

      <section className="editor">
        <label htmlFor="language">Programming Language</label>

        <select
          id="language"
          value={language}
          onChange={(e) => setLanguage(e.target.value)}
        >
          <option>Java</option>
          <option>JavaScript</option>
          <option>Python</option>
          <option>TypeScript</option>
          <option>C++</option>
        </select>

        <label htmlFor="code">Your Code</label>

        <textarea
          id="code"
          value={code}
          onChange={(e) => setCode(e.target.value)}
          placeholder="Paste your code here..."
          rows="14"
        />

        <div className="button-group">
          <button onClick={handleReview} disabled={loading}>
            {loading ? "Reviewing..." : "Review Code"}
          </button>

          <button
            className="clear-button"
            onClick={handleClear}
            disabled={loading}
          >
            Clear Code
          </button>
        </div>
      </section>

      {error && <p className="error">{error}</p>}

      {review && (
        <section className="results">
          <h2>Review Results</h2>

          <p>
            <strong>Summary:</strong> {review.summary}
          </p>

          <p>
            <strong>Overall Risk:</strong> {review.overallRisk}
          </p>

          <h3>Findings</h3>

          {review.findings.length === 0 ? (
            <p>No issues found!</p>
          ) : (
            review.findings.map((finding, index) => (
              <article className="finding" key={index}>
                <h4>{finding.issue}</h4>

                <p>
                  <strong>Severity:</strong>{" "}
                  <span
                    className={`severity ${(finding.severity || "")
                      .trim()
                      .toLowerCase()}`}
                  >
                    {finding.severity}
                  </span>
                </p>

                <p>{finding.explanation}</p>

                <p>
                  <strong>Suggested Fix:</strong>{" "}
                  {finding.suggestedFix}
                </p>
              </article>
            ))
          )}
        </section>
      )}
    </main>
  );
}

export default App;
