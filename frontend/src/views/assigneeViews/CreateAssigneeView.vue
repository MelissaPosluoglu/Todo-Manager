<script setup lang="ts">
import { Button, ButtonGroup, Input } from "agnostic-vue";
import config from "@/config";
import { showToast, Toast } from "@/ts/toasts";
import { faCheck, faXmark } from "@fortawesome/free-solid-svg-icons";
import { useRouter } from "vue-router";
import {FontAwesomeIcon} from "@fortawesome/vue-fontawesome";
import { ref } from "vue";


/**
 * Reactive object for storing new assignee details
 * Contains `prename`, `name`, and `email` fields
 */
let newAssignee ={
    prename: "",
    name: "",
    email: "",
};

/**
 * Reference to track validity of the first name
 */
const assigneePrenameValidation = ref(true);


/**
 * Reference to track validity of the last name
 */
const assigneeNameValidation = ref(true);


/**
 * Reference to track validity of the email
 */
const assigneeEmailValidation = ref(true);


/**
 * Vue Router instance for navigation.
 * */
const navigationRouter = useRouter();


/**
 * Validates the assignee data and
 * sends a POST request to create a new assignee.
 */
function postAssignee ()  {
    fetch(`${config.apiBaseUrl}/assignees`, {
        method: "POST",
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(newAssignee),
    })
        .then(serverResponse => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to create Assignee: ${serverResponse.statusText}`);
            }
            return serverResponse.json();
        })
        .then(jsonData => {
            showToast(new Toast("Success", `Successfully created a new assignee with ID ${jsonData.id}!`, "success", faCheck, 5));
            navigationRouter.push('/assignees');
        })
        .catch(error => {
            console.error("Error creating Assignee:", error.message);
            showToast(new Toast("Error", error.message || "Unexpected error occurred.", "error", faXmark, 10));
        });
}

/**
 * Checks if an assignee with the same details already exists (excluding the current one when editing).
 *
 * @param callback - Callback to return whether a duplicate exists.
 */
function isDuplicateAssignee(callback: (isDuplicate: boolean) => void) {
    fetch(`${config.apiBaseUrl}/assignees`, {
        method: "GET",
        headers: { "Content-Type": "application/json" },
    })
        .then((response) => {
            if (!response.ok) {
                throw new Error(`Failed to fetch assignees. Status: ${response.status}`);
            }
            return response.json();
        })
        .then((assignees) => {
            const isDuplicate = assignees.some(
                (assignee: any) =>
                    assignee.prename.trim().toLowerCase() === newAssignee.prename.trim().toLowerCase() &&
                    assignee.name.trim().toLowerCase() === newAssignee.name.trim().toLowerCase() &&
                    assignee.email.trim().toLowerCase() === newAssignee.email.trim().toLowerCase()
            );
            callback(isDuplicate);
        })
        .catch((error) => {
            console.error("Error checking for duplicate assignee:", error.message);
            showToast(new Toast("Error", "Unable to check for duplicates.", "error", faXmark, 5));
            callback(false);
        });
}
/**
 * This function validates the input fields to ensure
 * that all required data is filled out and checks that
 * the email address ends with ".uni-stuttgart.de".
 */
function assigneeSubmission() {
    if (!inputValidation()) {
        showToast(
            new Toast(
                "Error",
                "All required fields must be completed.",
                "error",
                faXmark,
                5
            )
        );
        return;
    }

    if (!newAssignee.email.endsWith(".uni-stuttgart.de")) {
        assigneeEmailValidation.value = false;
        showToast(
            new Toast(
                "Error",
                "The email address must end with .uni-stuttgart.de.",
                "error",
                faXmark,
                5
            )
        );
        return;
    }

    isDuplicateAssignee((isDuplicate) => {
        if (isDuplicate) {
            showToast(
                new Toast(
                    "Error",
                    "An assignee with the same details already exists.",
                    "error",
                    faXmark,
                    5
                )
            );
            return;
        }

        postAssignee();
    });
}

/**
 * Validates the input fields for the new assignee form
 *
 * @returns {boolean} Returns `true` if all fields are valid, otherwise `false`
 */
function inputValidation(): boolean {
    const { prename, name, email } = newAssignee;

    const trimmedPrename = prename.trim();
    const trimmedName = name.trim();
    const trimmedEmail = email.trim();

    assigneePrenameValidation.value = trimmedPrename.length > 0;
    assigneeNameValidation.value = trimmedName.length > 0;
    assigneeEmailValidation.value = trimmedEmail.length > 0;

    return assigneePrenameValidation.value && assigneeNameValidation.value && assigneeEmailValidation.value;
}


</script>

<template>
    <section class="assigneeDetailsContainer">
        <h1 class="pageTitle">Add New Assignee</h1>
        <form @submit.prevent="assigneeSubmission">
            <div class="formFields">
                <div class="inputField">
                    <label for="firstName" class="fieldLabel">First Name</label>
                    <input
                        id="firstName"
                        v-model="newAssignee.prename"
                        placeholder="Enter first name here..."
                        type="text"
                        class="inputBox"
                    />
                </div>
                <div class="inputField">
                    <label for="lastName" class="fieldLabel">Last Name</label>
                    <input
                        id="lastName"
                        v-model="newAssignee.name"
                        placeholder="Enter last name here..."
                        type="text"
                        class="inputBox"
                    />
                </div>
                <div class="inputField">
                    <label for="emailField" class="fieldLabel">Email Address</label>
                    <input
                        id="emailField"
                        v-model="newAssignee.email"
                        placeholder="Enter email here..."
                        type="text"
                        class="inputBox"
                    />
                </div>
            </div>
            <div class="actionButtons">
                <ButtonGroup ariaLabel="Action Buttons">
                    <Button mode="primary" type="submit">
                        <FontAwesomeIcon icon="check" /> Save
                    </Button>
                    <Button mode="secondary" @click="navigationRouter.push('/assignees');">
                        <FontAwesomeIcon icon="times" /> Cancel
                    </Button>
                </ButtonGroup>
            </div>
        </form>
    </section>
</template>

<style scoped>
.assigneeDetailsContainer {
    background-color: #ffffff;
    max-width: 600px;
    margin: 50px auto;
    padding: 20px;
    border: 5px solid #2e7d32;
    border-radius: 10px;
    box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.pageTitle {
    text-align: center;
    font-size: 28px;
    color: #2e7d32;
    margin-bottom: 20px;
    font-weight: bold;
}

.inputField {
    margin-bottom: 20px;
}

.fieldLabel {
    font-weight: bold;
    color: #4caf50;
    display: block;
    margin-bottom: 8px;
    font-size: 16px;
}

.inputBox {
    width: 100%;
    border: 2px solid #000000;
    border-radius: 5px;
    font-size: 16px;
    font-weight: bold;
    color: #333333;
    padding: 10px;
    background-color: #ffffff;
    transition: border-color 0.3s ease, background-color 0.3s ease;
}

.inputBox:focus {
    border-color: #4caf50;
    outline: none;
}

.inputBox::placeholder {
    color: #808080;
    font-weight: normal;
}


.actionButtons {
    display: flex;
    justify-content: space-between;
    margin-top: 20px;
}

button[mode="primary"] {
    background-color: #4caf50;
    color: white;
    font-weight: bold;
}

button[mode="primary"]:hover {
    background-color: #388e3c;
}

button[mode="secondary"] {
    background-color: #f44336;
    color: white;
    font-weight: bold;
}

button[mode="secondary"]:hover {
    background-color: #d32f2f;
}
</style>
