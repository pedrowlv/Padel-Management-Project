/*
This example creates the students views using directly the DOM Api
But you can create the views in a different way, for example, for the student details you can:
    createElement("ul",
        createElement("li", "Name : " + student.name),
        createElement("li", "Number : " + student.number)
    )
or
    ul(
        li("Name : " + student.name),
        li("Number : " + student.name)
    )
Note: You have to use the DOM Api, but not directly
*/

const API_BASE_URL = "http://localhost:8080/"

function getHome(mainContent){

    const h1 = document.createElement("h1")
    const text = document.createTextNode("Home")
    h1.appendChild(text)
    mainContent.replaceChildren(h1)
}

function getClubs(mainContent){
    fetch(API_BASE_URL + "clubs/")
        .then(res => res.json())
        .then(students => {
            const div = document.createElement("div")

            const h1 = document.createElement("h1")
            const text = document.createTextNode("Clubs")
            h1.appendChild(text)
            div.appendChild(h1)

            students.forEach(s => {
                const p = document.createElement("p")
                const a = document.createElement("a")
                const aText1 = document.createTextNode("cid: " + s.cid);
                const aText2 = document.createTextNode("name: " + s.name);
                const aText3 = document.createTextNode("cid: " + s.owner.name);

                a.appendChild(aText1)
                a.appendChild(aText2)
                a.appendChild(aText3)
                a.href="#clubs/" + s.cid
                p.appendChild(a)
                div.appendChild(p)
            })
            mainContent.replaceChildren(div)
        })
}

export const handlers = {
    getHome,
    getClubs
}

export default handlers