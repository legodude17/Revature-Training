const student = {
    name: "john",
    rollNo: 101,
    marks: [78, 95, 82],

    getAverage() {
        return this.marks.reduce((sum, n) => sum + n) / this.marks.length;
    },
};

console.log(`Name: ${student.name} | rollNo: ${student.rollNo} | marks: ${student.marks} | Average: ${student.getAverage()}`);