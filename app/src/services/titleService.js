
import api from './api';

const titleService = {

    async createTitle(data) {
        const response = await api.post('/titles', data);
        return response.data;
    },

    async updateTitle(id, data) {
        await api.put(`/titles/${id}`, data);
    },

    async deleteTitle(id) {
        await api.delete(`/titles/${id}`);
    },

    async getAllTitles() {
        const response = await api.get('/titles');
        return response.data.titles;
    },

    async getTitle(id) {
        const response = await api.get(`/titles/${id}`);
        return response.data;
    },

    async getGenres(titleId) {
        const response = await api.get(
            `/titles/${titleId}/genres`
        );
        return response.data.genres;
    },

    async getQualities(titleId) {
        const response = await api.get(
            `/titles/${titleId}/qualities`
        );
        return response.data.qualities;
    },

    async getViewingGuidelines(titleId) {
        const response = await api.get(
            `/titles/${titleId}/viewing-guidelines`
        );
        return response.data.viewingGuidelines;
    },

    async getSeasons(titleId) {
        const response = await api.get(
            `/titles/${titleId}/seasons`
        );
        return response.data.seasons;
    },

    async getEpisodes(seasonId) {
        const response = await api.get(
            `/seasons/${seasonId}/episodes`
        );
        return response.data.episodes;
    },

    async createSeason(titleId, data) {
        const response = await api.post(
            `/titles/${titleId}/seasons`,
            data
        );

        return response.data;
    },

    async updateSeason(seasonId, data) {
        await api.put(`/seasons/${seasonId}`, data);
    },

    async deleteSeason(seasonId) {
        await api.delete(`/seasons/${seasonId}`);
    },

    async createEpisode(seasonId, data) {
        const response = await api.post(
            `/seasons/${seasonId}/episodes`,
            data
        );

        return response.data;
    },

    async updateEpisode(episodeId, data) {
        await api.put(`/episodes/${episodeId}`, data);
    },

    async deleteEpisode(episodeId) {
        await api.delete(`/episodes/${episodeId}`);
    },

    async addGenre(titleId, genreId) {
        await api.put(`/titles/${titleId}/genres/${genreId}`);
    },

    async removeGenre(titleId, genreId) {
        await api.delete(`/titles/${titleId}/genres/${genreId}`);
    },

    async addQuality(titleId, qualityId) {
        await api.put(`/titles/${titleId}/qualities/${qualityId}`);
    },

    async removeQuality(titleId, qualityId) {
        await api.delete(`/titles/${titleId}/qualities/${qualityId}`);
    },

    async addViewingGuideline(titleId, guidelineId) {
        await api.put(
            `/titles/${titleId}/viewing-guidelines/${guidelineId}`
        );
    },

    async removeViewingGuideline(titleId, guidelineId) {
        await api.delete(
            `/titles/${titleId}/viewing-guidelines/${guidelineId}`
        );
    },

};

export default titleService;
