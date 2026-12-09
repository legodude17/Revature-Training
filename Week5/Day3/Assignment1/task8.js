function countVowels(str) {
    return str.toLowerCase().split('').reduce((count, ch) => count += 'aeiou'.includes(ch), 0);
}

console.log(countVowels("Morning!"));
console.log(countVowels("Evening!"));
console.log(countVowels("aaaaaaaa"));