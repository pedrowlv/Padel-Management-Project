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