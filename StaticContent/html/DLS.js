export function createElement(type, attributes = {}, ...children) {
    const element = document.createElement(type);


    Object.entries(attributes).forEach(([key, value]) => {
        if (key === 'className') {
            element.className = value;
        } else {
            element.setAttribute(key, value);
        }
    });

    children.forEach(child => {
        if (typeof child === 'string') {
            element.appendChild(document.createTextNode(child));
        } else if (child instanceof Node) {
            element.appendChild(child);
        } else if (child != null) {
            element.appendChild(document.createTextNode(String(child)));
        }
    });

    return element;
}

export function div(attributesOrChild, ...children) {
    return createElement("div", attributesOrChild, ...children);
}

export function h1(attributesOrChild, ...children) {
    return createElement("h1", attributesOrChild, ...children);
}

export function h2(attributesOrChild, ...children) {
    return createElement("h2", attributesOrChild, ...children);
}

export function ul(attributesOrChild, ...children) {
    return createElement("ul", attributesOrChild, ...children);
}

export function li(attributesOrChild, ...children) {
    return createElement("li", attributesOrChild, ...children);
}

export function a(attributesOrChild, ...children) {
    return createElement("a", attributesOrChild, ...children);
}

export function p(attributesOrChild, ...children) {
    return createElement("p", attributesOrChild, ...children);
}

export function span(attributesOrChild, ...children) {
    return createElement("span", attributesOrChild, ...children);
}

export function img(attributesOrChild, ...children) {
    return createElement("img", attributesOrChild, ...children);
}

export function button(attributesOrChild, ...children) {
    return createElement("button", attributesOrChild, ...children);
}

export function input(attributesOrChild, ...children) {
    return createElement("input", attributesOrChild, ...children);
}

export function form(attributesOrChild, ...children) {
    return createElement("form", attributesOrChild, ...children);
}

export function label(attributesOrChild, ...children) {
    return createElement("label", attributesOrChild, ...children);
}

export function table(attributesOrChild, ...children) {
    return createElement("table", attributesOrChild, ...children);
}

export function thead(attributesOrChild, ...children) {
    return createElement("thead", attributesOrChild, ...children);
}

export function tbody(attributesOrChild, ...children) {
    return createElement("tbody", attributesOrChild, ...children);
}

export function tr(attributesOrChild, ...children) {
    return createElement("tr", attributesOrChild, ...children);
}

export function th(attributesOrChild, ...children) {
    return createElement("th", attributesOrChild, ...children);
}

export function td(attributesOrChild, ...children) {
    return createElement("td", attributesOrChild, ...children);
}

export function nav(attributesOrChild, ...children) {
    return createElement("nav", attributesOrChild, ...children);
}

export function header(attributesOrChild, ...children) {
    return createElement("header", attributesOrChild, ...children);
}

export function footer(attributesOrChild, ...children) {
    return createElement("footer", attributesOrChild, ...children);
}

export function section(attributesOrChild, ...children) {
    return createElement("section", attributesOrChild, ...children);
}

export function article(attributesOrChild, ...children) {
    return createElement("article", attributesOrChild, ...children);
}

export function h4(attributesOrChild, ...children) {
    return createElement("h4", attributesOrChild, ...children);
}