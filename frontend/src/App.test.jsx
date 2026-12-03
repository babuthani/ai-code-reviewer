
import { vi } from "vitest";
import { render, screen, fireEvent } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import App from "./App";

describe("AI Code Review Assistant", () => {

  test("renders the application heading", () => {
    render(<App />);

    expect(
      screen.getByText("AI Code Review Assistant")
    ).toBeInTheDocument();
  });

  test("shows the programming language selector", () => {
    render(<App />);

    expect(
      screen.getByLabelText("Programming Language")
    ).toBeInTheDocument();
  });

  test("shows the Review Code button", () => {
    render(<App />);

    expect(
      screen.getByRole("button", { name: "Review Code" })
    ).toBeInTheDocument();
  });

  test("shows an error when code is empty", async () => {
    const user = userEvent.setup();
    render(<App />);

    await user.click(
      screen.getByRole("button", { name: "Review Code" })
    );

    expect(
      screen.getByText("Please enter code to review.")
    ).toBeInTheDocument();
  });

  test("displays AI review results after successful response", async () => {
    global.fetch = vi.fn().mockResolvedValue({
      ok: true,
      json: async () => ({
        language: "Java",
        review: JSON.stringify({
          summary: "One issue found.",
          overallRisk: "HIGH",
          findings: [
            {
              severity: "HIGH",
              issue: "Division by zero",
              explanation: "The divisor can be zero.",
              suggestedFix: "Check the divisor before dividing."
            }
          ]
        })
      })
    });

    render(<App />);

    fireEvent.change(screen.getByLabelText("Your Code"), {
      target: {
        value: "public int divide(int a, int b) { return a / b; }"
      }
    });

    await userEvent.setup().click(
      screen.getByRole("button", { name: "Review Code" })
    );

    expect(await screen.findByText("One issue found."))
      .toBeInTheDocument();

    expect(screen.getByText("Division by zero"))
      .toBeInTheDocument();
  });

});
test("shows an error when backend request fails", async () => {
  global.fetch = vi.fn().mockResolvedValue({
    ok: false,
    json: async () => ({
      message: "Server error"
    })
  });

  render(<App />);

  fireEvent.change(screen.getByLabelText("Your Code"), {
    target: { value: "int a = 10;" }
  });

  await userEvent.setup().click(
    screen.getByRole("button", { name: "Review Code" })
  );

  expect(await screen.findByText("Server error"))
    .toBeInTheDocument();
});
test("shows loading state while review is running", async () => {
  global.fetch = vi.fn(() => new Promise(() => {}));

  render(<App />);

  fireEvent.change(screen.getByLabelText("Your Code"), {
    target: { value: "int a = 10;" }
  });

  await userEvent.setup().click(
    screen.getByRole("button", { name: "Review Code" })
  );

  expect(
    screen.getByRole("button", { name: "Reviewing..." })
  ).toBeInTheDocument();
});
test("clears the code when Clear Code is clicked", async () => {
  const user = userEvent.setup();
  render(<App />);

  const codeInput = screen.getByLabelText("Your Code");

  fireEvent.change(codeInput, {
    target: { value: "int a = 10;" }
  });

  await user.click(
    screen.getByRole("button", { name: "Clear Code" })
  );

  expect(codeInput).toHaveValue("");
});
