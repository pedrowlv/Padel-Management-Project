import {loginViews} from "../views/loginViews.js";
import {errorViews} from "../views/errorViews.js";
import {usersData} from "../data/usersData.js";
import {setGlobalToken} from "../utils/config.js";

async function getLogin(mainContent){
    try{
        loginViews.viewLogin(mainContent)
    } catch(error) {
        console.error("Error fetching login:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function getSignUp(mainContent){
    try{
        loginViews.viewSignUp(mainContent)
    } catch(error) {
        console.error("Error fetching sign up:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function afterLogin(mainContent){
    try{
        const {name, password} = JSON.parse(sessionStorage.getItem("loginData"));
        const user = await usersData.matchUser(name, password)
        sessionStorage.removeItem('loginData');
        sessionStorage.setItem('token', user.token);
        sessionStorage.setItem('uid', user.id);
        setGlobalToken(user.token)
        loginViews.viewAfterLogin(mainContent, name)
    } catch(error) {
        console.error("Error after login:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const loginHandler = {
    getLogin,
    getSignUp,
    afterLogin
}