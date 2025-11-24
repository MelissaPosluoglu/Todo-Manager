<script setup lang="ts">
import {onMounted, ref} from 'vue';
import {Button, Input} from 'agnostic-vue';
import {FontAwesomeIcon} from '@fortawesome/vue-fontawesome';
import config from '@/config';
import {showToast, Toast} from '@/ts/toasts';
import {faCheck, faDownload, faTimes} from '@fortawesome/free-solid-svg-icons';
import {useRouter} from 'vue-router';
import type Todo from "@/model/TodoInterface"


// List of filtered Todos
const filteredTodoList = ref<Todo[]>([]);

// Search query for filtering Todos by title
const searchTitleQuery = ref<string>('');

// Full list of Todos
const router = useRouter();

// Current sorting criteria ('title' or 'dueDate')
const sortCriteria = ref<string>('title');

// Vue Router instance for navigation
const todoList = ref<Todo[]>([]);



/**
 * Fetches all Todos from the server and populates the state
 */
function getTodos() {
    fetch(`${config.apiBaseUrl}/todos`, { method: 'GET' })
        .then(serverResponse => serverResponse.json())
        .then(jsonData => jsonData as Todo[])
        .then(todos => {
            todos.forEach(todo => {
                todo.createdDate = new Date(todo.createdDate);
                todo.dueDate = new Date(todo.dueDate);
                todo.finishedDate = todo.finishedDate ? new Date(todo.finishedDate) : null;
            });
            todoList.value = todos;
            filterUnfinishedTodos();
        })
        .catch(error => showToast(new Toast('Error', error, 'error', faTimes, 10)));
}


/**
 * Organizes Todos by their due dates in ascending order.
 */
function organizeTodosByDeadline() {
    sortCriteria.value = 'dueDate';
    filteredTodoList.value.sort((firstDate, secondDate) =>
        new Date(firstDate.dueDate).getTime() - new Date(secondDate.dueDate).getTime());

}


/**
 * Displays all Todos without any filtering.
 */
function displayAllTodos() {
    filteredTodoList.value = [...todoList.value];
}


/**
 * Organizes Todos alphabetically by title.
 */
function arrangeTodosAlphabetically() {
    sortCriteria.value = 'title';
    filteredTodoList.value.sort(({ title: firstTitle }, { title: secondTitle }) => firstTitle.localeCompare(secondTitle));

}


/**
 * Filters Todos to display only unfinished items.
 */
function filterUnfinishedTodos() {
    filteredTodoList.value = todoList.value.filter(({ finished }) => !finished);

}

/**
 * Converts a Date object to a formatted string
 *
 * @param {Date} inputDate Date object to format
 * @returns {string} Formatted date string or "Invalid Date" if the date is invalid
 */
function convertToFormattedDateTime(inputDate: Date): string {
    if (!inputDate) {
        return "Invalid Date";
    }

    const yyyy = inputDate.getFullYear();
    const mm = String(inputDate.getMonth() + 1).padStart(2, '0');
    const dd = String(inputDate.getDate()).padStart(2, '0');
    const hh = String(inputDate.getHours()).padStart(2, '0');
    const min = String(inputDate.getMinutes()).padStart(2, '0');

    return `${dd}-${mm}-${yyyy} ${hh}:${min}`;
}

/**
 * Filters Todos to display only finished items.
 */
function displayCompletedTodos() {
    filteredTodoList.value = todoList.value.filter(({ finished }) => finished);

}

/**
 * Redirects the user to the Todo creation page.
 */
function redirectToTodo() {
    router.push('/create-todo');
}


/**
 * Filters Todos based on the title matching the search query.
 */
function filterTodosByTitle() {
    const query = searchTitleQuery.value.toLowerCase();
    filteredTodoList.value = todoList.value.filter(todo => {
        const title = todo.title.toLowerCase();
        return title.includes(query);
    });
}

/**
 * Determines the sorting action based on the selected criteria and applies it
 */
function organizeTodos() {
    const actions: Record<string, () => void> = {
        title: arrangeTodosAlphabetically,
        dueDate: organizeTodosByDeadline
    };

    (actions[sortCriteria.value] || (() => console.warn('Unknown sorting criteria:', sortCriteria.value)))();
}


/**
 * Toggles the "finished" state of a Todo and updates it on the server
 *
 * @param {Todo} todo Todo item to toggle the "finished" state
 */
function putTodoFinished(todo: Todo) {
    const modifiedTodo = { ...todo, finished: !todo.finished };

    fetch(`${config.apiBaseUrl}/todos/${todo.id}`, {
        method: "PUT",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(modifiedTodo),
    })
        .then((serverResponse) => {
            if (!serverResponse.ok) {
                throw new Error("Unable to update the status of the Todo item");
            }
            return serverResponse.json();
        })
        .then(() => {
            todo.finished = !todo.finished;
            const statusMessage = todo.finished ? "completed" : "open";
            showToast(
                new Toast(
                    "Success",
                    `Todo "${todo.title}" has been updated to ${statusMessage}.`,
                    "success",
                    faCheck,
                    5
                )
            );
            organizeTodos();
        })
        .catch((error) => {
            showToast(
                new Toast(
                    "Error",
                    error.message || "An unexpected error occurred while updating the Todo.",
                    "error",
                    faTimes,
                    5
                )
            );
        });
}


/**
 * Downloads the list of Todos as a CSV file from the server
 */
function downloadCsv() {
    fetch(`${config.apiBaseUrl}/csv-downloads/todos`)
        .then(serverResponse => serverResponse.ok ? serverResponse.blob() : Promise.reject('Error: CSV download failed'))
        .then(fileBlob => {
            const downloadLink = document.createElement('a');
            downloadLink.href = URL.createObjectURL(fileBlob);
            downloadLink.download = 'todos.csv';
            downloadLink.click();
        })
        .catch(err => console.error('Download failed:', err));
}

// Fetch Todos when the component is mounted
onMounted(() => {
    getTodos();
});

</script>

<template>
    <div>
        <h1 class="page-title">Todos</h1>
        <div class="filter-sort-buttons">
            <div class="filter-search">

                <input
                    v-model="searchTitleQuery"
                    @input="filterTodosByTitle"
                    placeholder="Search for a title..."
                    aria-label="Search for a title"
                    class="search-input"
                />
            </div>
            <div class="filter-sort">
                <Button @click="displayAllTodos">All</Button>
                <Button @click="filterUnfinishedTodos">Open</Button>
                <Button @click="displayCompletedTodos">Finished</Button>
                <select v-model="sortCriteria" @change="organizeTodos" class="sort-select">
                    <option value="title">Sort by Title</option>
                    <option value="dueDate">Sort by Due Date</option>
                </select>
            </div>
            <div class="action-buttons">
                <Button class="addTodoBtn" @click="redirectToTodo" mode="primary">
                    <FontAwesomeIcon icon="plus" style="margin-right: 8px;" />
                    Add New Todo
                </Button>
                <Button class="csvDownloadBtn" @click="downloadCsv" mode="primary">
                    <FontAwesomeIcon icon="download" style="margin-right: 8px;" />
                    Download CSV
                </Button>
            </div>

        </div>
        <table class="todo-table">
            <thead>
            <tr>
                <th @click="arrangeTodosAlphabetically">Title</th>
                <th class="description">Description</th>
                <th>Created Date</th>
                <th class="dueDate" @click="organizeTodosByDeadline">Due Date</th>
                <th class="finished">Finished</th>
                <th class="finishedDate">Finished Date</th>
                <th class="assignees">Assignees</th>
                <th class="actions">Actions</th>
            </tr>
            </thead>
            <tbody>

            <tr v-for="todo in filteredTodoList" :key="todo.id" class="hover-row">
                <td>{{ todo.title }}</td>
                <td class="description">{{ todo.description }}</td>
                <td class="dueDate">{{ convertToFormattedDateTime(todo.createdDate) }}</td>
                <td class="dueDate">{{ convertToFormattedDateTime(todo.dueDate) }}</td>
                <td class="finished">{{ todo.finished ? 'Finished' : 'Open' }}</td>
                <td class="finishedDate" v-if="todo.finished && todo.finishedDate">{{ convertToFormattedDateTime(todo.finishedDate) }}</td>
                <td v-else>Not Finished</td>
                <td class="assignees">
                    <input
                        type="checkbox"
                        :checked="todo.finished"
                        @change="putTodoFinished(todo)"
                    />
                    <span>
                {{ todo.assigneeList.map(assignee => assignee.prename + ' ' + assignee.name).join(', ') }}
           </span>

                </td>
                <td class="actions">
                    <Button class="btnEdit" @click="router.push(`/todos/${todo.id}`)">
                        <FontAwesomeIcon class="mie4" icon="pen-to-square" />
                        Edit
                    </Button>

                </td>
            </tr>
            </tbody>
        </table>
    </div>
</template>

<style scoped>
.page-title {
    text-align: center;
    font-size: 24px;
    color: #2e7d32;
    margin-bottom: 20px;
}

.filter-sort-buttons {
    display: flex;
    justify-content: space-between;
    margin-bottom: 20px;
}

.search-input {
    width: 100%;
    padding: 10px;
    font-size: 16px;
    border: 1px solid #ccc;
    border-radius: 5px;
}

.todo-table {
    width: 100%;
    border-collapse: collapse;
    font-size: 16px;
    background-color: #f4f7f6;;
    color: #000; /* Schwarze Schrift */
}

.todo-table th {
    background-color: #388e3c; /* Dunkleres Grün */
    color: #fff; /* Weiße Schrift für Header */
    text-align: left;
    padding: 10px;
}

.todo-table td {
    padding: 10px;
    border-bottom: 1px solid #ddd;
}

.todo-table tr:nth-child(even) {
    background-color: #f4f7f6;;
}

.todo-table tr:hover {
    background-color: #e8f5e9;
}

button.addTodoBtn {
    background-color: #4caf50;
    color: white;
    border-radius: 5px;
    padding: 10px 15px;
    font-size: 16px;
}

button.addTodoBtn:hover {
    background-color: #388e3c;
}

button.btnEdit {
    background-color: #4caf50;
    color: white;
    border-radius: 5px;
    padding: 8px 12px;
}

button.btnEdit:hover {
    background-color: #388e3c;
}

button.csvDownloadBtn {
    background-color: #4caf50;
    color: white;
    border-radius: 5px;
    padding: 10px 15px;
}

button.csvDownloadBtn:hover {
    background-color: #388e3c;
}

.assignees input[type="checkbox"] {
    margin-right: 8px;
}
</style>

