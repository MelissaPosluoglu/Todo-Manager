<script setup lang="ts">
import { Button, ButtonGroup, Input, Spinner } from "agnostic-vue";
import config from "@/config";
import { showToast, Toast } from "@/ts/toasts";
import { faCheck, faXmark } from "@fortawesome/free-solid-svg-icons";
import { useRoute, useRouter } from "vue-router";
import { FontAwesomeIcon } from "@fortawesome/vue-fontawesome";
import { onMounted, ref } from "vue";

/**
 * Enumeration representing the loading state of the page.
 */
enum PageState {
    LOADING,
    SUCCESS,
    ERROR,
}

/**
 * State variable representing the current loading state of the page
 */
const pageState = ref(PageState.LOADING);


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
 * Object representing the data of the assignee being managed
 */
let assigneeData = {
    prename: "",
    name: "",
    email: "",
};


/**
 * Vue Router instance for navigation.
 */
const navigationRouter = useRouter();

/**
 * Vue Route instance to access route parameters
 */
const route = useRoute();

/**
 * Current Assignee id extracted from the route parameters.
 */
const currentAssigneeId = ref(String(route.params.id));;


/**
 * Validates the input fields for the new assignee form
 *
 * @returns {boolean} Returns `true` if all fields are valid, otherwise `false`
 */
function inputValidation(): boolean {
    const { prename, name, email } = assigneeData;

    const trimmedPrename = prename.trim();
    const trimmedName = name.trim();
    const trimmedEmail = email.trim();

    assigneePrenameValidation.value = trimmedPrename.length > 0;
    assigneeNameValidation.value = trimmedName.length > 0;
    assigneeEmailValidation.value = trimmedEmail.length > 0;

    return assigneePrenameValidation.value && assigneeNameValidation.value && assigneeEmailValidation.value;
}

/**
 * Handles submission of the assignee form.
 * Validates required fields and email format.
 */
function putAssignee() {
    const requestUrl = `${config.apiBaseUrl}/assignees/${currentAssigneeId.value}`;
    const requestOptions = {
        method: "PUT",
        headers: {
            'Content-Type': 'application/json',
        },
        body: JSON.stringify(assigneeData),
    };

    fetch(requestUrl, requestOptions)
        .then(serverResponse => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to update assignee with ID ${currentAssigneeId.value}`);
            }
            return serverResponse.json();
        })
        .then(updatedData => {
            console.log("Updated Assignee:", updatedData);
            showToast(
                new Toast(
                    "Success",
                    `Assignee with ID ${updatedData.id} has been successfully updated.`,
                    "success",
                    faCheck,
                    5
                )
            );
            navigationRouter.push('/assignees');
        })
        .catch(err => {
            console.error("Error updating assignee:", err.message);
            showToast(new Toast("Error", err.message || "Unexpected error", "error", faXmark, 10));
        });
}


/**
 * Retrieves an assignee's details by their id
 * Handles errors and updates the page state accordingly
 *
 * @param {string} id id of the assignee to fetch.
 */

function retrieveAssignee(id: string) {
    const apiUrl = `${config.apiBaseUrl}/assignees/${id}`;

    fetch(apiUrl)
        .then(serverResponse => {
            if (serverResponse.status === 404) {
                throw new Error(`Assignee with ID ${id} not found.`);
            }
            if (!serverResponse.ok) {
                throw new Error(`Server error: ${serverResponse.statusText}`);
            }
            return serverResponse.json();
        })
        .then(jsonData => {
            if (!jsonData || !jsonData.id) {
                throw new Error(`Invalid response for assignee with ID: ${id}`);
            }
            assigneeData.prename = jsonData.prename || "";
            assigneeData.name = jsonData.name || "";
            assigneeData.email = jsonData.email || "";
            pageState.value = PageState.SUCCESS;
        })
        .catch(err => {
            console.error("Error:", err.message);
            showToast(
                new Toast(
                    "Error",
                    err.message || "Failed to load assignee details.",
                    "error",
                    faXmark,
                    10
                )
            );
            pageState.value = PageState.ERROR;
        });
}

/**
 * Deletes an assignee by their ID
 */
function deleteAssignee() {
    const deleteUrl = `${config.apiBaseUrl}/assignees/${currentAssigneeId.value}`;

    fetch(deleteUrl, { method: "DELETE" })
        .then(response => {
            if (!response.ok) {
                throw new Error(`Failed to delete assignee with ID ${currentAssigneeId.value}`);
            }
            return response.json();
        })
        .then(deletedData => {
            showToast(
                new Toast(
                    "Success",
                    `Assignee with ID ${deletedData.id} was successfully removed.`,
                    "success",
                    faCheck,
                    5
                )
            );
            navigationRouter.push('/assignees');
        })
        .catch(err => {
            const errorMessage = err.message || "An unexpected error occurred while deleting.";
            showToast(new Toast("Error", errorMessage, "error", faXmark, 10));
        });
}

/**
 * Checks if an assignee with the same details already exists.
 *
 * @param callback - A callback function that returns `true` if a duplicate exists, otherwise `false`.
 */

function isDuplicateAssignee(callback: (isDuplicate: boolean) => void) {
    fetch(`${config.apiBaseUrl}/assignees`, {
        method: "GET",
        headers: { "Content-Type": "application/json" },
    })
        .then((serverResponse) => {
            if (!serverResponse.ok) {
                throw new Error(`Failed to fetch assignees. Status: ${serverResponse.status}`);
            }
            return serverResponse.json();
        })
        .then((assignees) => {
            const isDuplicate = assignees.some(
                (assignee: any) =>
                    assignee.prename.trim().toLowerCase() === assignee.prename.trim().toLowerCase() &&
                    assignee.name.trim().toLowerCase() === assignee.name.trim().toLowerCase() &&
                    assignee.email.trim().toLowerCase() === assignee.email.trim().toLowerCase()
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

    if (!assigneeData.email.endsWith(".uni-stuttgart.de")) {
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

        putAssignee();
    });
}

/**
 * Calls the `retrieveAssignee` function to fetch the assignee
 * details based on the current `currentAssigneeId` value.
 */
onMounted(() => {
    retrieveAssignee(currentAssigneeId.value);
});
</script>


<template>
    <div class="detailsSection">
        <h1 class="pageTitle">Assignee Details - ID: {{ currentAssigneeId }}</h1>
        <section>
            <div v-if="pageState === PageState.LOADING" class="loadingSection">
                <Spinner />
                <p>Loading assignee details, please wait...</p>
            </div>

            <div v-else-if="pageState === PageState.SUCCESS" class="assigneeDetailsContainer">
                <form @submit.prevent="assigneeSubmission">
                    <div class="formFields">
                        <div class="inputField">
                            <label for="firstName" class="fieldLabel">First Name</label>
                            <input
                                id="firstName"
                                v-model="assigneeData.prename"
                                placeholder="Enter first name here..."
                                type="text"
                                class="inputBox"
                                :class="{ 'is-invalid': !assigneePrenameValidation }"
                            />
                        </div>

                        <div class="inputField">
                            <label for="lastName" class="fieldLabel">Last Name</label>
                            <input
                                id="lastName"
                                v-model="assigneeData.name"
                                placeholder="Enter last name here..."
                                type="text"
                                class="inputBox"
                                :class="{ 'is-invalid': !assigneeNameValidation }"
                            />
                        </div>

                        <div class="inputField">
                            <label for="emailField" class="fieldLabel">Email Address</label>
                            <input
                                id="emailField"
                                v-model="assigneeData.email"
                                placeholder="Enter email address here..."
                                type="text"
                                class="inputBox"
                                :class="{ 'is-invalid': !assigneeEmailValidation }"
                            />
                        </div>
                    </div>

                    <div class="actionButtons">
                        <ButtonGroup ariaLabel="Action Buttons">
                            <Button mode="primary" @click="putAssignee">
                                <FontAwesomeIcon icon="check" /> Save
                            </Button>
                            <Button mode="secondary" @click="deleteAssignee">
                                <FontAwesomeIcon icon="trash" /> Remove
                            </Button>
                            <Button mode="cancel" class="cancelButton" @click="navigationRouter.push('/assignees')">
                                <FontAwesomeIcon icon="times" /> Cancel
                            </Button>

                        </ButtonGroup>
                    </div>
                </form>
            </div>

            <div v-else-if="pageState === PageState.ERROR" class="errorSection">
                <p class="errorMessage">
                    Unable to locate an assignee with id: {{ currentAssigneeId }}
                </p>
                <p>
                    Please ensure the id is correct.
                </p>
            </div>
        </section>
    </div>
</template>


<style scoped>
.detailsSection {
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

.errorSection {
    text-align: center;
    color: red;
    font-weight: bold;
    margin-top: 20px;
}

.errorMessage {
    font-size: 18px;
}

.cancelButton {
    background-color: #4caf50;
    color: white;
    font-weight: bold;
    padding: 8px 12px;
    border-radius: 5px;
    font-size: 14px;
    cursor: pointer;
    transition: background-color 0.3s ease;
}

.cancelButton:hover {
    background-color: #388e3c;
}
</style>
