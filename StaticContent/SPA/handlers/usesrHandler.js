import {userViews} from "../views/userViews.js";
import {usersData} from "../data/usersData.js";
import {errorViews} from "../views/errorViews.js";

async function getUser(mainContent, params){
    try{
        const user = await usersData.fetchUserById(params.uid);
        userViews.viewUser(user, mainContent);
    } catch(error){
        console.error("Error fetching user:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

async function createUser(mainContent){
    try{
        const userData = JSON.parse(sessionStorage.getItem("userData"));
        const { name, email, password } = userData;
        const user = await usersData.createUser(name, email , password);
        sessionStorage.removeItem('userData');
        userViews.viewCreateUser(mainContent, user);
    } catch(error){
        console.error("Error creating user:", error);
        errorViews.viewError(mainContent, error.message)
    }
}

export const userHandler = {
    getUser,
    createUser
}