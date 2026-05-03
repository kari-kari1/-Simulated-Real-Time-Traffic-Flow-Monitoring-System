<template>
  <section class="vehicle-panel">
    <div class="toolbar">
      <div class="search">
        <label for="vehicleSearch">车牌号</label>
        <input
          id="vehicleSearch"
          v-model.trim="searchQuery"
          type="search"
          placeholder="输入车牌号搜索"
        />
      </div>

      <div class="search">
        <label for="typeFilter">车辆类型</label>
        <select id="typeFilter" v-model="typeFilter">
          <option value="all">全部</option>
          <option value="car">小汽车</option>
          <option value="taxi">出租车</option>
          <option value="truck">货车</option>
          <option value="ambulance">救护车</option>
        </select>
      </div>

      <button class="refresh" type="button" :disabled="loading" @click="fetchVehicles">
        {{ loading ? "刷新中" : "刷新" }}
      </button>
    </div>

    <div v-if="errorMessage" class="notice">{{ errorMessage }}</div>

    <div class="metrics">
      <div>
        <span>车辆总数</span>
        <strong>{{ filteredVehicles.length }}</strong>
      </div>
      <div>
        <span>平均速度</span>
        <strong>{{ averageSpeed }} km/h</strong>
      </div>
      <div>
        <span>超速车辆</span>
        <strong>{{ overspeedCount }}</strong>
      </div>
    </div>

    <div class="table-wrap">
      <table>
        <thead>
          <tr>
            <th>车牌号</th>
            <th>经度</th>
            <th>纬度</th>
            <th>速度</th>
            <th>类型</th>
            <th>更新时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="vehicle in filteredVehicles" :key="vehicle.id || vehicle.carId">
            <td>{{ vehicle.carId }}</td>
            <td>{{ formatNumber(vehicle.longitude) }}</td>
            <td>{{ formatNumber(vehicle.latitude) }}</td>
            <td>{{ formatSpeed(vehicle.speed) }}</td>
            <td>{{ vehicleTypeText(vehicle.type) }}</td>
            <td>{{ formatTime(vehicle.timestamp) }}</td>
          </tr>
          <tr v-if="!loading && filteredVehicles.length === 0">
            <td colspan="6" class="empty">暂无车辆数据</td>
          </tr>
        </tbody>
      </table>
    </div>
  </section>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from "vue";
import { getVehicleList } from "../api/vehicle";

const vehicles = ref([]);
const searchQuery = ref("");
const typeFilter = ref("all");
const loading = ref(false);
const errorMessage = ref("");
let intervalId = null;

const filteredVehicles = computed(() => {
  const query = searchQuery.value.toLowerCase();
  return vehicles.value.filter((vehicle) => {
    const matchesType = typeFilter.value === "all" || vehicle.type === typeFilter.value;
    const matchesQuery = !query || String(vehicle.carId || "").toLowerCase().includes(query);
    return matchesType && matchesQuery;
  });
});

const averageSpeed = computed(() => {
  const speeds = filteredVehicles.value.map((vehicle) => Number(vehicle.speed)).filter(Number.isFinite);
  if (!speeds.length) return "0.0";
  const total = speeds.reduce((sum, speed) => sum + speed, 0);
  return (total / speeds.length).toFixed(1);
});

const overspeedCount = computed(() =>
  filteredVehicles.value.filter((vehicle) => Number(vehicle.speed) > 80).length
);

async function fetchVehicles() {
  loading.value = true;
  errorMessage.value = "";
  try {
    vehicles.value = await getVehicleList();
  } catch (error) {
    errorMessage.value = `车辆数据获取失败：${error.message}`;
  } finally {
    loading.value = false;
  }
}

function formatNumber(value) {
  const number = Number(value);
  return Number.isFinite(number) ? number.toFixed(6) : "-";
}

function formatSpeed(value) {
  const number = Number(value);
  return Number.isFinite(number) ? `${number.toFixed(1)} km/h` : "-";
}

function formatTime(value) {
  if (!value) return "-";
  const date = new Date(value);
  if (Number.isNaN(date.getTime())) return String(value);
  return date.toLocaleString("zh-CN", { hour12: false });
}

function vehicleTypeText(type) {
  return {
    car: "小汽车",
    taxi: "出租车",
    truck: "货车",
    ambulance: "救护车",
  }[type] || type || "-";
}

onMounted(() => {
  fetchVehicles();
  intervalId = setInterval(fetchVehicles, 3000);
});

onBeforeUnmount(() => {
  if (intervalId) clearInterval(intervalId);
});
</script>
