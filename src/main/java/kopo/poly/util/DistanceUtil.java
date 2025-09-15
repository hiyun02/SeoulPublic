package kopo.poly.util;

import kopo.poly.dto.CollegeDTO;
import kopo.poly.dto.MapDTO;

import java.util.List;

public class DistanceUtil {
    //10진수를 radian(라디안)으로 변환
    private static double deg2rad(double deg){
        return (deg * Math.PI/180.0);
    }
    //radian(라디안)을 10진수로 변환
    private static double rad2deg(double rad){
        return (rad * 180 / Math.PI);
    }
    private static double distance(double lat1, double lon1, double lat2, double lon2) {
        double theta = lon1 - lon2;
        double dist = Math.sin(deg2rad(lat1)) * Math.sin(deg2rad(lat2)) + Math.cos(deg2rad(lat1)) * Math.cos(deg2rad(lat2)) * Math.cos(deg2rad(theta));
        dist = Math.acos(dist);
        dist = rad2deg(dist);
        dist = dist * 60 * 1.1515;
        dist = dist * 1.609344;
        return Math.round(dist*100)/100.00;
    }

    public static List<CollegeDTO> sortByLatLon(List<CollegeDTO> pList, MapDTO mapDTO) {

        System.out.println("입력받은 리스트의 크기 : " + pList.size());
        double lat = Double.parseDouble(mapDTO.getY());
        double lon = Double.parseDouble(mapDTO.getX());
        System.out.println("가입된 사용자 주소좌표 lat : "+lat+" , lon : "+lon);

        int len = pList.size();
        for (int i = 0; i < len; i++) {
            CollegeDTO cDTO = pList.get(i);
            double cDistance = distance(lat, lon, Double.parseDouble(cDTO.getPoint().getY()),Double.parseDouble(cDTO.getPoint().getX()) );
            System.out.println(cDistance);
            pList.get(i).setDistFromUserAddr(cDistance);
        }

        for(int i=0;i<len-1;i++) {
            for(int j=i+1;j<len;j++) {
                CollegeDTO iDTO = pList.get(i);
                CollegeDTO jDTO = pList.get(j);
                //장렬 기준 : 입력받은 위치와의 거리
                if(iDTO.getDistFromUserAddr()>jDTO.getDistFromUserAddr()) {
                    CollegeDTO tmpDTO = iDTO;
                    pList.set(i,jDTO);
                    pList.set(j, tmpDTO);
                }
            }
        }

        return pList;
    }


}