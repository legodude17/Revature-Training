export {};

const student: [number, string, number] = [101, "John", 89];
console.log("Student ID:", student[0]);
console.log("Student Name:", student[1]);
console.log("Marks:", student[2]);

const [id, name, marks] = student;
console.log("Student Name in Uppercase:", name.toUpperCase());