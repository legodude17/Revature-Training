console.log("FUNCTIONS");

function getExperienceLevelIf(experience) {
    if (experience < 1) {
        return "Beginner";
    } else if (experience >= 1 && experience < 3) {
        return "Intermediate";
    } else {
        return "Expert";
    }
}

function getExperienceSwitch(experience) {
    switch (true) {
        case experience < 1:
            return "Beginner";
        case experience >= 1 && experience < 3:
            return "Intermediate";
        default:
            return "Expert";
    }
}

console.log(getExperienceLevelIf(0));
console.log(getExperienceLevelIf(2));
console.log(getExperienceLevelIf(3));
console.log(getExperienceLevelIf(5));

console.log("SWITCH");

console.log(getExperienceSwitch(0));
console.log(getExperienceSwitch(2));
console.log(getExperienceSwitch(3));
console.log(getExperienceSwitch(5));

console.log("FOR LOOP");
for (let i = 0; i < 5; i++) {
    console.log(i);
}

console.log("WHILE LOOP");
let i = 0;
while (i < 5) {
    console.log(i++);
}

const arr = [1, 2, 3, 4, 5];

console.log("FOR IN LOOP");
for (const i in arr) {
    console.log(i);
}

console.log("FOR OF LOOP");
for (const i of arr) {
    console.log(i);
}