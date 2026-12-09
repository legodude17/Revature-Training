function getGrade(marks) {
    if (marks < 50) return "F";
    else if (marks < 75) return "C";
    else if (marks < 90) return "B";
    else return "A";
}

console.log(getGrade(100));
console.log(getGrade(90));
console.log(getGrade(89));
console.log(getGrade(75));
console.log(getGrade(74));
console.log(getGrade(50));
console.log(getGrade(40));