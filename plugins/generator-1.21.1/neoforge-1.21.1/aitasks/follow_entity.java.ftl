<#include "aiconditions.java.ftl">
<#if !data.isWaterEntity()>
this.goalSelector.addGoal(${cbi+1}, new FollowMobGoal(this, ${field$speed}, (float) ${field$maxrange}, (float) ${field$followarea})<@conditionCode field$condition/>);
</#if>