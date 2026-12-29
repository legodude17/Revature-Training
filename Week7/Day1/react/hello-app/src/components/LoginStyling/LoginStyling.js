import { LoginWrapper } from "./LoginStyling.styled";

const LoginStyling = () => (
    <LoginWrapper data-testid="LoginStyling">
        LoginStyling Component
        Username:
        <br></br>
        <input type="text"></input>
        <br></br>
        Password:
        <br></br>
        <input type="password" value="password"></input>
        <br></br>

        <button Variant="warning"></button>
    </LoginWrapper>
);

export default LoginStyling;
