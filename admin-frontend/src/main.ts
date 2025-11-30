import { createApp } from 'vue';
import { createPinia } from 'pinia';
import App from './App.vue';
import router from './router';
import './style.css';
import { useAuthStore } from './stores/auth';
import { configureApiClient } from './services/api';

const app = createApp(App);
const pinia = createPinia();
app.use(pinia);
app.use(router);

const authStore = useAuthStore(pinia);
configureApiClient(authStore);

try {
	await authStore.bootstrap();
} catch (error) {
	console.error('Auth bootstrap failed', error);
}

await router.isReady();
app.mount('#app');
