function largest(num1, num2, num3) {
    if (num1 > num2 && num1 > num3) {
        console.log("num1 is largest");
    } else if (num2 > num3) {
        console.log("num2 is largest");
    } else {
        console.log("num3 is largest");
    }
}

largest(1, 2, 3);
largest(3, 2, 1);
largest(2, 3, 1);