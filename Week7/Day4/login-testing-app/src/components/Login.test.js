import { cleanup, render, screen } from '@testing-library/react';
import { describe, test, expect, afterEach } from '@jest/globals';
import '@testing-library/jest-dom/jest-globals';
import Login from './Login';

afterEach(cleanup);

describe("Login Component Testing", () => {
    test('Should display login heading', () => {
        render(<Login />);
        const heading = screen.getByRole('heading', { name: 'Login' });
        expect(heading).toBeInTheDocument();
    });

    test('Should display email input field', () => {
        render(<Login />);
        const emailInput = screen.getByPlaceholderText("Enter Email");
        expect(emailInput).toBeInTheDocument();
    });

    test('Should display password input field', () => {
        render(<Login />);
        const passwordInput = screen.getByPlaceholderText("Enter Password");
        expect(passwordInput).toBeInTheDocument();
    });
    
    test('Should login button', () => {
        render(<Login />);
        const loginButton = screen.getByRole("button", { name: "Login" });
        expect(loginButton).toBeInTheDocument();
    });

    test('Should have correct input types', () => {
        render(<Login />);
        const emailInput = screen.getByPlaceholderText("Enter Email");
        const passwordInput = screen.getByPlaceholderText("Enter Password");
        expect(emailInput).toHaveAttribute('type', 'email');
        expect(passwordInput).toHaveAttribute('type', 'password');
    });
});