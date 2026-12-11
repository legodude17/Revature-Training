document.getElementById("showDash").addEventListener("click", async ev => {
    const id = document.getElementById("userId").value;
    console.time("Fetch");
    try {
        // With Promise.all: ~200ms
        // Without Promise.all: ~400ms
        const data = await Promise.all(
            [
                /*await*/ fetch("https://jsonplaceholder.typicode.com/users/" + id).then(res => res.json()),
                /*await*/ fetch("https://jsonplaceholder.typicode.com/posts?userId=" + id).then(res => res.json()),
                /*await*/ fetch("https://jsonplaceholder.typicode.com/todos?userId=" + id).then(res => res.json())
            ]
        );
        console.log(data);
        document.getElementById("user").textContent = `Username: ${data[0].username} | Company: ${data[0].company.name}`;
        document.getElementById("postNum").textContent = `Number of posts: ${data[1].length}`;
        const postList = document.getElementById("postList");
        postList.innerHTML = "";
        for (let i = 0; i < 3 && i < data[1].length; i++) {
            const li = document.createElement("li");
            li.textContent = data[1][i].title;
            postList.appendChild(li);
        }
    } catch (err) {
        console.error(err);
        document.getElementById("user").textContent = `Request Failed: ${err.message}`;
    } finally {
        console.timeEnd("Fetch");
    }
});