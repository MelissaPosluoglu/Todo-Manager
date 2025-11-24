import {createRouter, createWebHistory} from 'vue-router'
import AssigneesView from "@/views/assigneeViews/AssigneesView.vue";
import DetailsAssigneeView from "@/views/assigneeViews/DetailsAssigneeView.vue";
import CreateAssigneeView from "@/views/assigneeViews/CreateAssigneeView.vue";
import TodosView from "@/views/todoViews/TodosView.vue";
import CreateTodoView from "@/views/todoViews/CreateTodoView.vue";
import DetailsTodoView from "@/views/todoViews/DetailsTodoView.vue";
import AboutView from "@/views/AboutView.vue";


const router = createRouter({
    history: createWebHistory(import.meta.env.BASE_URL),
    routes: [
      {
          path: '/assignees',
          name: 'assignees',
          component: AssigneesView
      },
      {
          path: '/create-assignee',
          name: 'createAssignee',
          component: CreateAssigneeView
      },
      {
          path: '/assignees/:id',
          name: 'detailsAssignee',
          component: DetailsAssigneeView
      },
      {
          path: '/',
          name: 'todos',
          component: TodosView
      },
      {
          path: '/create-todo',
          name: 'createToDo',
          component: CreateTodoView
      },
      {
          path: '/todos/:id',
          name: 'detailsTodo',
          component: DetailsTodoView
      },
      {
          path: '/about',
          name: 'about',
          component: AboutView
      }
  ]
})

export default router
