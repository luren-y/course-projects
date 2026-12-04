<template>
  <NavBar />
  <main class="app-main">
    <router-view />
  </main>
  <Footer />
</template>

<script setup>
import NavBar from './components/NavBar.vue'
import Footer from './components/Footer.vue'
</script>

<style>
.app-main {
  min-height: calc(100vh - 140px);
  padding: 20px 16px;
  max-width: 1200px;
  margin: 0 auto;
  width: 100%;
  box-sizing: border-box;
}
</style>
