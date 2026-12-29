/**
 * 
 * @param {(props: {interest: number}) => React.JSX.Element} Display 
 * @returns 
 */
export default function withInterestCalculator(Display) {
    /**
     * @param {{principal: number, rate: number, time: number}} props
     */
    return function InterestCalculatorDisplay({ principal, rate, time }) {
        const interest = (principal * rate * time) / 100;
        return (<Display interest={interest} />);
    }
}