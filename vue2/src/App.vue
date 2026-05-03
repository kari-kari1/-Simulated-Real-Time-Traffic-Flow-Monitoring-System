<template>
  <main class="app-shell">
    <header class="app-header">
      <div>
        <p>Traffic Monitor</p>
        <h1>道路运输车辆实时监测平台</h1>
      </div>
      <a href="http://localhost:8085/map.html" target="_blank" rel="noreferrer">打开监测地图</a>
    </header>
    <VehicleList />
  </main>
</template>

<script setup>
import VehicleList from "./components/VehicleList.vue";
</script>
